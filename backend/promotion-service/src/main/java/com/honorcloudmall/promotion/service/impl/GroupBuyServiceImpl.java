package com.honorcloudmall.promotion.service.impl;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.promotion.client.IdentityNotificationClient;
import com.honorcloudmall.promotion.domain.GroupBuyActivity;
import com.honorcloudmall.promotion.domain.GroupBuyMember;
import com.honorcloudmall.promotion.domain.GroupBuyTeam;
import com.honorcloudmall.promotion.dto.GroupBuyOrderContext;
import com.honorcloudmall.promotion.dto.GroupBuyTeamDto;
import com.honorcloudmall.promotion.mapper.GroupBuyActivityMapper;
import com.honorcloudmall.promotion.mapper.GroupBuyMemberMapper;
import com.honorcloudmall.promotion.mapper.GroupBuyTeamMapper;
import com.honorcloudmall.promotion.service.GroupBuyService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroupBuyServiceImpl implements GroupBuyService {
  private final GroupBuyActivityMapper activityMapper;
  private final GroupBuyTeamMapper teamMapper;
  private final GroupBuyMemberMapper memberMapper;
  private final IdentityNotificationClient notificationClient;

  public GroupBuyServiceImpl(
      GroupBuyActivityMapper activityMapper,
      GroupBuyTeamMapper teamMapper,
      GroupBuyMemberMapper memberMapper,
      IdentityNotificationClient notificationClient) {
    this.activityMapper = activityMapper;
    this.teamMapper = teamMapper;
    this.memberMapper = memberMapper;
    this.notificationClient = notificationClient;
  }

  @Override
  public List<GroupBuyActivity> ongoing() {
    return activityMapper.selectOngoing(LocalDateTime.now());
  }

  @Override
  public GroupBuyTeamDto getTeam(Long teamId) {
    GroupBuyTeam team = teamMapper.selectById(teamId);
    if (team == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "拼团不存在");
    }
    return toDto(team);
  }

  @Override
  public GroupBuyTeamDto getTeamByCode(String shareCode) {
    GroupBuyTeam team = teamMapper.selectByShareCode(shareCode);
    if (team == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "拼团口令无效");
    }
    return toDto(team);
  }

  @Override
  @Transactional
  public GroupBuyTeamDto openTeam(Long activityId, Long userId) {
    GroupBuyActivity activity = requireActive(activityId);
    String code = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    GroupBuyTeam team = new GroupBuyTeam();
    team.setActivityId(activityId);
    team.setShareCode(code);
    team.setLeaderUserId(userId);
    team.setMemberCount(1);
    team.setStatus("OPEN");
    int hours = activity.getHoursToExpire() != null ? activity.getHoursToExpire() : 24;
    team.setExpireAt(LocalDateTime.now().plusHours(hours));
    teamMapper.insert(team);
    insertMember(team.getId(), userId);
    return toDto(team);
  }

  @Override
  @Transactional
  public GroupBuyTeamDto joinTeam(Long teamId, Long userId) {
    GroupBuyTeam team = teamMapper.selectById(teamId);
    if (team == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "拼团不存在");
    }
    return joinInternal(team, userId);
  }

  @Override
  @Transactional
  public GroupBuyTeamDto joinByCode(String shareCode, Long userId) {
    GroupBuyTeam team = teamMapper.selectByShareCode(shareCode);
    if (team == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "拼团口令无效");
    }
    return joinInternal(team, userId);
  }

  @Override
  public GroupBuyOrderContext consumeForOrder(Long userId, Long teamId) {
    GroupBuyTeam team = teamMapper.selectById(teamId);
    if (team == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "拼团不存在");
    }
    if (!"SUCCESS".equals(team.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "拼团尚未成团");
    }
    long joined = memberMapper.countByTeamIdAndUserId(teamId, userId);
    if (joined == 0) {
      throw new BusinessException(ErrorCodes.FORBIDDEN, "您未参与该拼团");
    }
    GroupBuyActivity activity = activityMapper.selectById(team.getActivityId());
    if (activity == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "活动已结束");
    }
    return new GroupBuyOrderContext(
        teamId, activity.getId(), activity.getSkuId(), activity.getProductId(),
        activity.getGroupPrice(), activity.getTitle());
  }

  private GroupBuyTeamDto joinInternal(GroupBuyTeam team, Long userId) {
    if (!"OPEN".equals(team.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "拼团已结束");
    }
    if (team.getExpireAt() != null && team.getExpireAt().isBefore(LocalDateTime.now())) {
      team.setStatus("FAILED");
      teamMapper.updateById(team);
      throw new BusinessException(ErrorCodes.CONFLICT, "拼团已过期");
    }
    long exists = memberMapper.countByTeamIdAndUserId(team.getId(), userId);
    if (exists > 0) {
      return toDto(team);
    }
    insertMember(team.getId(), userId);
    team.setMemberCount(team.getMemberCount() + 1);
    GroupBuyActivity activity = requireActive(team.getActivityId());
    if (team.getMemberCount() >= activity.getRequiredMembers()) {
      team.setStatus("SUCCESS");
      notifyTeamSuccess(team, activity);
    }
    teamMapper.updateById(team);
    return toDto(teamMapper.selectById(team.getId()));
  }

  private void insertMember(Long teamId, Long userId) {
    GroupBuyMember m = new GroupBuyMember();
    m.setTeamId(teamId);
    m.setUserId(userId);
    memberMapper.insert(m);
  }

  private void notifyTeamSuccess(GroupBuyTeam team, GroupBuyActivity activity) {
    List<GroupBuyMember> members = memberMapper.selectByTeamId(team.getId());
    for (GroupBuyMember m : members) {
      Map<String, Object> body = new HashMap<>();
      body.put("userId", m.getUserId());
      body.put("title", "拼团成功");
      body.put("content", "「" + activity.getTitle() + "」已凑满 "
          + activity.getRequiredMembers() + " 人，拼团价 ¥" + activity.getGroupPrice()
          + "，快去下单吧。团号：" + team.getShareCode());
      notificationClient.createNotification(body);
    }
  }

  private GroupBuyActivity requireActive(Long activityId) {
    GroupBuyActivity activity = activityMapper.selectById(activityId);
    if (activity == null || activity.getStatus() != 1) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "拼团活动不存在");
    }
    LocalDateTime now = LocalDateTime.now();
    if (activity.getStartTime().isAfter(now) || activity.getEndTime().isBefore(now)) {
      throw new BusinessException(ErrorCodes.CONFLICT, "拼团活动未在进行中");
    }
    return activity;
  }

  private GroupBuyTeamDto toDto(GroupBuyTeam team) {
    GroupBuyActivity activity = activityMapper.selectById(team.getActivityId());
    List<GroupBuyMember> members = memberMapper.selectByTeamId(team.getId());
    List<Long> userIds = members.stream().map(GroupBuyMember::getUserId).toList();
    int required = activity != null && activity.getRequiredMembers() != null
        ? activity.getRequiredMembers() : 2;
    String shareUrl = "/group-buy?code=" + team.getShareCode();
    return new GroupBuyTeamDto(
        team.getId(), team.getShareCode(), team.getStatus(), team.getMemberCount(),
        required, team.getExpireAt(), activity, userIds, shareUrl);
  }
}
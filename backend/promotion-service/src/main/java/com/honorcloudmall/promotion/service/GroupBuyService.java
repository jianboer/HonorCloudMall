package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface GroupBuyService {
  public List<GroupBuyActivity> ongoing();
  public GroupBuyTeamDto getTeam(Long teamId);
  public GroupBuyTeamDto getTeamByCode(String shareCode);
  public GroupBuyTeamDto openTeam(Long activityId, Long userId);
  public GroupBuyTeamDto joinTeam(Long teamId, Long userId);
  public GroupBuyTeamDto joinByCode(String shareCode, Long userId);
  public GroupBuyOrderContext consumeForOrder(Long userId, Long teamId);
}

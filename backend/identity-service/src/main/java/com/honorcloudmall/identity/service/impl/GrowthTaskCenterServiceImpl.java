package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.GrowthTask;
import com.honorcloudmall.identity.domain.UserCheckIn;
import com.honorcloudmall.identity.domain.UserGrowth;
import com.honorcloudmall.identity.domain.UserTaskProgress;
import com.honorcloudmall.identity.dto.GrowthOverviewDto;
import com.honorcloudmall.identity.dto.GrowthTaskViewDto;
import com.honorcloudmall.identity.mapper.GrowthTaskMapper;
import com.honorcloudmall.identity.mapper.UserCheckInMapper;
import com.honorcloudmall.identity.mapper.UserGrowthMapper;
import com.honorcloudmall.identity.mapper.UserTaskProgressMapper;
import com.honorcloudmall.identity.service.GrowthTaskCenterService;
import com.honorcloudmall.identity.service.PointsService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GrowthTaskCenterServiceImpl implements GrowthTaskCenterService {
  private final UserGrowthMapper growthMapper;
  private final GrowthTaskMapper taskMapper;
  private final UserTaskProgressMapper progressMapper;
  private final UserCheckInMapper checkInMapper;
  private final PointsService pointsService;

  public GrowthTaskCenterServiceImpl(
      UserGrowthMapper growthMapper,
      GrowthTaskMapper taskMapper,
      UserTaskProgressMapper progressMapper,
      UserCheckInMapper checkInMapper,
      PointsService pointsService) {
    this.growthMapper = growthMapper;
    this.taskMapper = taskMapper;
    this.progressMapper = progressMapper;
    this.checkInMapper = checkInMapper;
    this.pointsService = pointsService;
  }

  @Override
  public GrowthOverviewDto overview(Long userId) {
    UserGrowth g = ensureGrowth(userId);
    boolean checkedToday = checkInMapper.countByUserIdAndCheckDate(userId, LocalDate.now()) > 0;
    List<GrowthTaskViewDto> tasks = listTasks(userId);
    return new GrowthOverviewDto(g.getLevel(), g.getGrowthValue(), checkedToday, tasks);
  }

  @Override
  @Transactional
  public GrowthOverviewDto checkIn(Long userId) {
    LocalDate today = LocalDate.now();
    if (checkInMapper.countByUserIdAndCheckDate(userId, today) > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "今日已签到");
    }
    UserCheckIn ci = new UserCheckIn();
    ci.setUserId(userId);
    ci.setCheckDate(today);
    ci.setGrowthReward(5);
    checkInMapper.insert(ci);
    addGrowth(userId, 5);
    pointsService.earn(userId, 10, "每日签到", "CHECKIN-" + today);
    completeTaskByCode(userId, "CHECKIN");
    return overview(userId);
  }

  @Override
  @Transactional
  public GrowthOverviewDto claimTask(Long userId, String taskCode) {
    GrowthTask task = taskMapper.selectByTaskCode(taskCode);
    if (task == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "任务不存在");
    }
    LocalDate day = task.getDaily() != null && task.getDaily() == 1 ? LocalDate.now() : LocalDate.EPOCH;
    UserTaskProgress p = progressMapper.selectByUserIdTaskIdAndDate(userId, task.getId(), day);
    if (p == null || p.getCompleted() == null || p.getCompleted() != 1) {
      throw new BusinessException(ErrorCodes.CONFLICT, "任务未完成");
    }
    if (p.getClaimed() != null && p.getClaimed() == 1) {
      throw new BusinessException(ErrorCodes.CONFLICT, "奖励已领取");
    }
    p.setClaimed(1);
    progressMapper.updateById(p);
    addGrowth(userId, task.getGrowthReward() != null ? task.getGrowthReward() : 0);
    if (task.getPointsReward() != null && task.getPointsReward() > 0) {
      pointsService.earn(userId, task.getPointsReward(), "任务奖励-" + task.getTitle(), task.getTaskCode());
    }
    return overview(userId);
  }

  @Override
  public void completeTaskByCode(Long userId, String taskCode) {
    GrowthTask task = taskMapper.selectByTaskCode(taskCode);
    if (task == null) {
      return;
    }
    LocalDate day = task.getDaily() != null && task.getDaily() == 1 ? LocalDate.now() : LocalDate.EPOCH;
    UserTaskProgress p = progressMapper.selectByUserIdTaskIdAndDate(userId, task.getId(), day);
    if (p == null) {
      p = new UserTaskProgress();
      p.setUserId(userId);
      p.setTaskId(task.getId());
      p.setProgressDate(day);
      p.setCompleted(1);
      p.setClaimed("CHECKIN".equals(taskCode) ? 0 : 0);
      progressMapper.insert(p);
    } else if (p.getCompleted() == null || p.getCompleted() != 1) {
      p.setCompleted(1);
      progressMapper.updateById(p);
    }
  }

  private List<GrowthTaskViewDto> listTasks(Long userId) {
    List<GrowthTask> all = taskMapper.selectList(null);
    List<GrowthTaskViewDto> out = new ArrayList<>();
    for (GrowthTask t : all) {
      LocalDate day = t.getDaily() != null && t.getDaily() == 1 ? LocalDate.now() : LocalDate.EPOCH;
      UserTaskProgress p = progressMapper.selectByUserIdTaskIdAndDate(userId, t.getId(), day);
      out.add(new GrowthTaskViewDto(
          t.getTaskCode(), t.getTitle(), t.getDescription(),
          p != null && p.getCompleted() != null && p.getCompleted() == 1,
          p != null && p.getClaimed() != null && p.getClaimed() == 1,
          t.getGrowthReward(), t.getPointsReward()));
    }
    return out;
  }

  private UserGrowth ensureGrowth(Long userId) {
    UserGrowth g = growthMapper.selectById(userId);
    if (g == null) {
      g = new UserGrowth();
      g.setUserId(userId);
      g.setLevel(1);
      g.setGrowthValue(0);
      g.setUpdatedAt(LocalDateTime.now());
      growthMapper.insert(g);
    }
    return g;
  }

  private void addGrowth(Long userId, int delta) {
    UserGrowth g = ensureGrowth(userId);
    int val = (g.getGrowthValue() != null ? g.getGrowthValue() : 0) + delta;
    g.setGrowthValue(val);
    g.setLevel(Math.min(10, 1 + val / 100));
    g.setUpdatedAt(LocalDateTime.now());
    growthMapper.updateById(g);
  }
}
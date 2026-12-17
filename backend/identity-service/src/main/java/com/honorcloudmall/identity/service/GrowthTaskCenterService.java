package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.dto.GrowthOverviewDto;

public interface GrowthTaskCenterService {

  GrowthOverviewDto overview(Long userId);

  GrowthOverviewDto checkIn(Long userId);

  GrowthOverviewDto claimTask(Long userId, String taskCode);

  void completeTaskByCode(Long userId, String taskCode);
}
package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.identity.dto.GrowthOverviewDto;
import com.honorcloudmall.identity.service.GrowthTaskCenterService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/growth")
public class GrowthController {
  private final GrowthTaskCenterService growthTaskCenterService;

  public GrowthController(GrowthTaskCenterService growthTaskCenterService) {
    this.growthTaskCenterService = growthTaskCenterService;
  }

  @GetMapping("/overview")
  public ApiResponse<GrowthOverviewDto> overview(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(growthTaskCenterService.overview(userId));
  }

  @PostMapping("/check-in")
  public ApiResponse<GrowthOverviewDto> checkIn(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(growthTaskCenterService.checkIn(userId));
  }

  @PostMapping("/tasks/{taskCode}/claim")
  public ApiResponse<GrowthOverviewDto> claim(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable String taskCode) {
    return ApiResponse.ok(growthTaskCenterService.claimTask(userId, taskCode));
  }

  @PostMapping("/tasks/BROWSE/complete")
  public ApiResponse<GrowthOverviewDto> browseComplete(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    growthTaskCenterService.completeTaskByCode(userId, "BROWSE");
    return ApiResponse.ok(growthTaskCenterService.overview(userId));
  }
}
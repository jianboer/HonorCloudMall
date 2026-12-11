package com.honorcloudmall.search.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.dto.RecommendForYouResponse;
import com.honorcloudmall.search.service.ProfileRecommendService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search/recommend")
public class RecommendController {
  private final ProfileRecommendService profileRecommendService;

  public RecommendController(ProfileRecommendService profileRecommendService) {
    this.profileRecommendService = profileRecommendService;
  }

  @GetMapping("/for-you")
  public ApiResponse<RecommendForYouResponse> forYou(
      @RequestHeader(value = ServiceConstants.HEADER_USER_ID, required = false) Long userId,
      @RequestParam(defaultValue = "8") int limit) {
    return ApiResponse.ok(profileRecommendService.recommendForYou(userId, limit));
  }

  /** 手动刷新订单共现（演示/运维） */
  @PostMapping("/cooccurrence/refresh")
  public ApiResponse<Integer> refreshCooccurrence() {
    return ApiResponse.ok(profileRecommendService.refreshCooccurrence());
  }
}

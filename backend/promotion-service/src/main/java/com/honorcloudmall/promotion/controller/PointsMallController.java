package com.honorcloudmall.promotion.controller;

import static com.honorcloudmall.common.core.constants.ServiceConstants.HEADER_IDEMPOTENT_KEY;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.promotion.domain.PointsRedeemItem;
import com.honorcloudmall.promotion.service.PointsMallService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/points-mall")
public class PointsMallController {
  private final PointsMallService pointsMallService;

  public PointsMallController(PointsMallService pointsMallService) {
    this.pointsMallService = pointsMallService;
  }

  @GetMapping("/items")
  public ApiResponse<List<PointsRedeemItem>> items() {
    return ApiResponse.ok(pointsMallService.listActive());
  }

  @PostMapping("/items/{id}/redeem")
  public ApiResponse<Void> redeem(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @PathVariable Long id) {
    pointsMallService.redeem(userId, id, idempotentKey);
    return ApiResponse.ok();
  }
}
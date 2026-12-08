package com.honorcloudmall.promotion.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.promotion.dto.ApplyCouponRequest;
import com.honorcloudmall.promotion.dto.ApplyCouponResponse;
import com.honorcloudmall.promotion.service.CouponService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/coupons/internal")
public class PromotionInternalController {
  private final CouponService couponService;

  public PromotionInternalController(CouponService couponService) {
    this.couponService = couponService;
  }

  @PostMapping("/apply")
  public ApiResponse<ApplyCouponResponse> apply(@Valid @RequestBody Map<String, Object> body) {
    Long userId = Long.valueOf(body.get("userId").toString());
    String code = String.valueOf(body.get("code"));
    var amount = new java.math.BigDecimal(body.get("orderAmount").toString());
    return ApiResponse.ok(couponService.applyForUser(userId, new ApplyCouponRequest(code, amount)));
  }

  @PostMapping("/mark-used")
  public ApiResponse<Void> markUsed(@RequestBody Map<String, Object> body) {
    Long userId = Long.valueOf(body.get("userId").toString());
    String code = String.valueOf(body.get("code"));
    String orderNo = String.valueOf(body.get("orderNo"));
    couponService.markUsed(userId, code, orderNo);
    return ApiResponse.ok();
  }
}
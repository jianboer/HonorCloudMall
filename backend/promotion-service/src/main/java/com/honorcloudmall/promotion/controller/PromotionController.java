package com.honorcloudmall.promotion.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.promotion.domain.Coupon;
import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.promotion.dto.ApplyCouponRequest;
import com.honorcloudmall.promotion.dto.ApplyCouponResponse;
import com.honorcloudmall.promotion.dto.CouponMineItem;
import com.honorcloudmall.promotion.dto.CouponSaveRequest;
import static com.honorcloudmall.common.core.constants.ServiceConstants.HEADER_IDEMPOTENT_KEY;
import com.honorcloudmall.promotion.service.CouponService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {
  private final CouponService couponService;

  public PromotionController(CouponService couponService) {
    this.couponService = couponService;
  }

  @GetMapping("/coupons")
  public ApiResponse<List<Coupon>> coupons() {
    return ApiResponse.ok(couponService.listActive());
  }

  @GetMapping("/coupons/mine")
  public ApiResponse<List<Coupon>> myCoupons(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(couponService.listClaimed(userId));
  }

  @GetMapping("/coupons/mine/detail")
  public ApiResponse<List<CouponMineItem>> myCouponsDetail(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(couponService.listMineDetailed(userId));
  }

  @PostMapping("/coupons/apply")
  public ApiResponse<ApplyCouponResponse> apply(@Valid @RequestBody ApplyCouponRequest request) {
    return ApiResponse.ok(couponService.apply(request));
  }

  @PostMapping("/coupons/{code}/claim")
  public ApiResponse<Void> claim(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @org.springframework.web.bind.annotation.PathVariable String code) {
    couponService.claim(userId, code, idempotentKey);
    return ApiResponse.ok();
  }

  @PostMapping("/coupons/admin/save")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Long> saveCoupon(@Valid @RequestBody CouponSaveRequest request) {
    return ApiResponse.ok(couponService.create(request));
  }
}
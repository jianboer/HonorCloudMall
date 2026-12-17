package com.honorcloudmall.promotion.service;

import com.honorcloudmall.promotion.domain.Coupon;
import com.honorcloudmall.promotion.dto.ApplyCouponRequest;
import com.honorcloudmall.promotion.dto.ApplyCouponResponse;
import com.honorcloudmall.promotion.dto.CouponMineItem;
import com.honorcloudmall.promotion.dto.CouponSaveRequest;
import java.util.List;

public interface CouponService {

  List<Coupon> listActive();

  List<Coupon> listClaimed(Long userId);

  List<CouponMineItem> listMineDetailed(Long userId);

  ApplyCouponResponse applyForUser(Long userId, ApplyCouponRequest request);

  void markUsed(Long userId, String code, String orderNo);

  ApplyCouponResponse apply(ApplyCouponRequest request);

  void claim(Long userId, String code);

  void claim(Long userId, String code, String idempotentKey);

  Long create(CouponSaveRequest request);
}
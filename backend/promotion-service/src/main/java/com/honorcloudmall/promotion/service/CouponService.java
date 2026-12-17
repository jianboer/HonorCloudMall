package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.promotion.domain.Coupon;
import com.honorcloudmall.promotion.dto.ApplyCouponRequest;
import com.honorcloudmall.promotion.dto.ApplyCouponResponse;
import com.honorcloudmall.promotion.dto.CouponMineItem;
import com.honorcloudmall.promotion.dto.CouponSaveRequest;
import com.honorcloudmall.promotion.domain.CouponUserClaim;
import com.honorcloudmall.promotion.mapper.CouponMapper;
import com.honorcloudmall.promotion.mapper.CouponUserClaimMapper;
import com.honorcloudmall.common.redis.IdempotentService;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface CouponService {
  public List<Coupon> listActive();
  public List<Coupon> listClaimed(Long userId);
  public List<CouponMineItem> listMineDetailed(Long userId);
  public ApplyCouponResponse applyForUser(Long userId, ApplyCouponRequest request);
  public void markUsed(Long userId, String code, String orderNo);
  public ApplyCouponResponse apply(ApplyCouponRequest request);
  public void claim(Long userId, String code);
  public void claim(Long userId, String code, String idempotentKey);
  public Long create(CouponSaveRequest request);
}

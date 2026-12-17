package com.honorcloudmall.promotion.service.impl;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.redis.IdempotentService;
import com.honorcloudmall.promotion.domain.Coupon;
import com.honorcloudmall.promotion.domain.CouponUserClaim;
import com.honorcloudmall.promotion.dto.ApplyCouponRequest;
import com.honorcloudmall.promotion.dto.ApplyCouponResponse;
import com.honorcloudmall.promotion.dto.CouponMineItem;
import com.honorcloudmall.promotion.dto.CouponSaveRequest;
import com.honorcloudmall.promotion.mapper.CouponMapper;
import com.honorcloudmall.promotion.mapper.CouponUserClaimMapper;
import com.honorcloudmall.promotion.service.CouponService;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponServiceImpl implements CouponService {
  private final CouponMapper couponMapper;
  private final CouponUserClaimMapper claimMapper;
  private final IdempotentService idempotentService;

  public CouponServiceImpl(
      CouponMapper couponMapper,
      CouponUserClaimMapper claimMapper,
      IdempotentService idempotentService) {
    this.couponMapper = couponMapper;
    this.claimMapper = claimMapper;
    this.idempotentService = idempotentService;
  }

  @Override
  public List<Coupon> listActive() {
    return couponMapper.selectActive(LocalDateTime.now());
  }

  @Override
  public List<Coupon> listClaimed(Long userId) {
    List<CouponUserClaim> claims = claimMapper.selectByUserId(userId);
    if (claims.isEmpty()) {
      return List.of();
    }
    List<String> codes = claims.stream().map(CouponUserClaim::getCouponCode).distinct().toList();
    return couponMapper.selectByCodes(codes);
  }

  @Override
  public List<CouponMineItem> listMineDetailed(Long userId) {
    List<CouponUserClaim> claims = claimMapper.selectByUserIdOrderByIdDesc(userId);
    if (claims.isEmpty()) {
      return List.of();
    }
    return claims.stream().map(claim -> {
      Coupon coupon = couponMapper.selectByCode(claim.getCouponCode());
      if (coupon == null) {
        return null;
      }
      String status = claim.getUsedOrderNo() != null && !claim.getUsedOrderNo().isBlank()
          ? "USED"
          : isWithinValidity(coupon) ? "UNUSED" : "EXPIRED";
      String cat = coupon.getCategory() != null ? coupon.getCategory() : "通用";
      return new CouponMineItem(
          coupon.getCode(),
          coupon.getTitle(),
          cat,
          coupon.getDiscountAmount(),
          coupon.getMinAmount(),
          status,
          claim.getClaimedAt(),
          claim.getUsedOrderNo());
    }).filter(Objects::nonNull).toList();
  }

  @Override
  public ApplyCouponResponse applyForUser(Long userId, ApplyCouponRequest request) {
    CouponUserClaim claim = claimMapper.selectByUserIdAndCouponCode(userId, request.code());
    if (claim == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请先领取优惠券");
    }
    if (claim.getUsedOrderNo() != null && !claim.getUsedOrderNo().isBlank()) {
      throw new BusinessException(ErrorCodes.CONFLICT, "优惠券已使用");
    }
    return apply(request);
  }

  @Override
  @Transactional
  public void markUsed(Long userId, String code, String orderNo) {
    CouponUserClaim claim = claimMapper.selectByUserIdAndCouponCode(userId, code);
    if (claim == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "未领取该优惠券");
    }
    claim.setUsedOrderNo(orderNo);
    claim.setUsedAt(LocalDateTime.now());
    claimMapper.updateById(claim);
  }

  @Override
  public ApplyCouponResponse apply(ApplyCouponRequest request) {
    Coupon coupon = couponMapper.selectByCode(request.code());
    if (coupon == null || coupon.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "优惠券不存在或已失效");
    }
    ensureWithinValidity(coupon);
    if (request.orderAmount().compareTo(coupon.getMinAmount()) < 0) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "未达到优惠券使用门槛");
    }
    BigDecimal discount = coupon.getDiscountAmount();
    BigDecimal pay = request.orderAmount().subtract(discount).max(BigDecimal.ZERO);
    return new ApplyCouponResponse(coupon.getCode(), coupon.getTitle(), discount, pay);
  }

  @Override
  @Transactional
  public void claim(Long userId, String code) {
    claim(userId, code, null);
  }

  @Override
  @Transactional
  public void claim(Long userId, String code, String idempotentKey) {
    if (idempotentKey != null && !idempotentKey.isBlank()) {
      if (!idempotentService.accept("promo:claim:" + userId, idempotentKey, Duration.ofHours(24))) {
        throw new BusinessException(ErrorCodes.CONFLICT, "领券请求重复");
      }
    }
    Coupon coupon = couponMapper.selectByCode(code);
    if (coupon == null || coupon.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "优惠券不存在或已失效");
    }
    ensureWithinValidity(coupon);
    long existing = claimMapper.countByUserIdAndCouponCode(userId, code);
    if (existing > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "已领取过该优惠券");
    }
    CouponUserClaim row = new CouponUserClaim();
    row.setUserId(userId);
    row.setCouponCode(code);
    row.setClaimedAt(LocalDateTime.now());
    claimMapper.insert(row);
  }

  @Override
  public Long create(CouponSaveRequest request) {
    long count = couponMapper.countByCode(request.code());
    if (count > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "优惠券码已存在");
    }
    Coupon coupon = new Coupon();
    coupon.setCode(request.code());
    coupon.setTitle(request.title());
    coupon.setDiscountAmount(request.discountAmount());
    coupon.setMinAmount(request.minAmount());
    coupon.setStatus(1);
    coupon.setCategory(request.category() != null && !request.category().isBlank() ? request.category() : "通用");
    if (request.startTime() != null && request.endTime() != null && request.endTime().isBefore(request.startTime())) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "结束时间须晚于开始时间");
    }
    coupon.setStartTime(request.startTime());
    coupon.setEndTime(request.endTime());
    couponMapper.insert(coupon);
    return coupon.getId();
  }

  private static boolean isWithinValidity(Coupon coupon) {
    LocalDateTime now = LocalDateTime.now();
    if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
      return false;
    }
    if (coupon.getEndTime() != null && !now.isBefore(coupon.getEndTime())) {
      return false;
    }
    return coupon.getStatus() != null && coupon.getStatus() == 1;
  }

  private static void ensureWithinValidity(Coupon coupon) {
    if (!isWithinValidity(coupon)) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "优惠券不在有效期内");
    }
  }
}
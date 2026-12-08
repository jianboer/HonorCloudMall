package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.promotion.domain.Coupon;
import com.honorcloudmall.promotion.dto.ApplyCouponRequest;
import com.honorcloudmall.promotion.dto.ApplyCouponResponse;
import com.honorcloudmall.promotion.dto.CouponSaveRequest;
import com.honorcloudmall.promotion.mapper.CouponMapper;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CouponService {
  private final CouponMapper couponMapper;

  public CouponService(CouponMapper couponMapper) {
    this.couponMapper = couponMapper;
  }

  public List<Coupon> listActive() {
    return couponMapper.selectList(new LambdaQueryWrapper<Coupon>().eq(Coupon::getStatus, 1));
  }

  public ApplyCouponResponse apply(ApplyCouponRequest request) {
    Coupon coupon = couponMapper.selectOne(new LambdaQueryWrapper<Coupon>().eq(Coupon::getCode, request.code()));
    if (coupon == null || coupon.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "优惠券不存在或已失效");
    }
    if (request.orderAmount().compareTo(coupon.getMinAmount()) < 0) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "未达到优惠券使用门槛");
    }
    BigDecimal discount = coupon.getDiscountAmount();
    BigDecimal pay = request.orderAmount().subtract(discount).max(BigDecimal.ZERO);
    return new ApplyCouponResponse(coupon.getCode(), coupon.getTitle(), discount, pay);
  }

  public Long create(CouponSaveRequest request) {
    Long count = couponMapper.selectCount(new LambdaQueryWrapper<Coupon>().eq(Coupon::getCode, request.code()));
    if (count > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "优惠券码已存在");
    }
    Coupon coupon = new Coupon();
    coupon.setCode(request.code());
    coupon.setTitle(request.title());
    coupon.setDiscountAmount(request.discountAmount());
    coupon.setMinAmount(request.minAmount());
    coupon.setStatus(1);
    couponMapper.insert(coupon);
    return coupon.getId();
  }
}
package com.honorcloudmall.promotion.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.promotion.domain.Coupon;
import com.honorcloudmall.promotion.mapper.CouponMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CouponMaintenanceJob {
  private final CouponMapper couponMapper;

  public CouponMaintenanceJob(CouponMapper couponMapper) {
    this.couponMapper = couponMapper;
  }

  /** 将已过期的券标记为失效（status=0） */
  @Scheduled(fixedDelay = 300_000)
  public void disableExpiredCoupons() {
    LocalDateTime now = LocalDateTime.now();
    List<Coupon> expired = couponMapper.selectList(new LambdaQueryWrapper<Coupon>()
        .eq(Coupon::getStatus, 1)
        .isNotNull(Coupon::getEndTime)
        .lt(Coupon::getEndTime, now)
        .last("LIMIT 200"));
    for (Coupon coupon : expired) {
      coupon.setStatus(0);
      couponMapper.updateById(coupon);
    }
  }
}
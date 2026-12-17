package com.honorcloudmall.promotion.job;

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
    List<Coupon> expired = couponMapper.selectExpiredActive(LocalDateTime.now(), 200);
    for (Coupon coupon : expired) {
      coupon.setStatus(0);
      couponMapper.updateById(coupon);
    }
  }
}
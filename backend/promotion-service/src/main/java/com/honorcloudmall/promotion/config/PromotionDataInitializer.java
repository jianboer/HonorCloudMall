package com.honorcloudmall.promotion.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.promotion.domain.Coupon;
import com.honorcloudmall.promotion.mapper.CouponMapper;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class PromotionDataInitializer implements CommandLineRunner {
  private final CouponMapper couponMapper;

  public PromotionDataInitializer(CouponMapper couponMapper) {
    this.couponMapper = couponMapper;
  }

  @Override
  public void run(String... args) {
    seed("HONOR10", "满100减10", "10", "100");
    seed("HONOR50", "满500减50", "50", "500");
  }

  private void seed(String code, String title, String discount, String min) {
    Long count = couponMapper.selectCount(new LambdaQueryWrapper<Coupon>().eq(Coupon::getCode, code));
    if (count > 0) {
      return;
    }
    Coupon c = new Coupon();
    c.setCode(code);
    c.setTitle(title);
    c.setDiscountAmount(new BigDecimal(discount));
    c.setMinAmount(new BigDecimal(min));
    c.setStatus(1);
    couponMapper.insert(c);
  }
}
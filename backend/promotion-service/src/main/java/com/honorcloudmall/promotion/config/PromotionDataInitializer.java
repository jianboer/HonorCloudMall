package com.honorcloudmall.promotion.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.promotion.domain.Coupon;
import com.honorcloudmall.promotion.domain.FullReductionRule;
import com.honorcloudmall.promotion.mapper.CouponMapper;
import com.honorcloudmall.promotion.mapper.FullReductionRuleMapper;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class PromotionDataInitializer implements CommandLineRunner {
  private final CouponMapper couponMapper;
  private final FullReductionRuleMapper fullReductionRuleMapper;

  public PromotionDataInitializer(CouponMapper couponMapper, FullReductionRuleMapper fullReductionRuleMapper) {
    this.couponMapper = couponMapper;
    this.fullReductionRuleMapper = fullReductionRuleMapper;
  }

  @Override
  public void run(String... args) {
    seed("HONOR10", "满100减10", "10", "100", "新人");
    seed("HONOR50", "满500减50", "50", "500", "满减");
    seedFullReduction("满200减30", "200", "30");
  }

  private void seed(String code, String title, String discount, String min, String category) {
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
    c.setCategory(category);
    couponMapper.insert(c);
  }

  private void seedFullReduction(String title, String min, String reduction) {
    Long count = fullReductionRuleMapper.selectCount(new LambdaQueryWrapper<FullReductionRule>()
        .eq(FullReductionRule::getTitle, title));
    if (count > 0) {
      return;
    }
    FullReductionRule r = new FullReductionRule();
    r.setTitle(title);
    r.setMinAmount(new BigDecimal(min));
    r.setReductionAmount(new BigDecimal(reduction));
    r.setStatus(1);
    fullReductionRuleMapper.insert(r);
  }
}
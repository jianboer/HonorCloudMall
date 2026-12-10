package com.honorcloudmall.promotion.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.promotion.domain.Coupon;
import com.honorcloudmall.promotion.domain.FullReductionRule;
import com.honorcloudmall.promotion.domain.FlashPromotion;
import com.honorcloudmall.promotion.domain.FlashPromotionItem;
import com.honorcloudmall.promotion.domain.GroupBuyActivity;
import com.honorcloudmall.promotion.mapper.CouponMapper;
import com.honorcloudmall.promotion.mapper.FlashPromotionItemMapper;
import com.honorcloudmall.promotion.mapper.FlashPromotionMapper;
import com.honorcloudmall.promotion.mapper.FullReductionRuleMapper;
import com.honorcloudmall.promotion.mapper.GroupBuyActivityMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class PromotionDataInitializer implements CommandLineRunner {
  private final CouponMapper couponMapper;
  private final FullReductionRuleMapper fullReductionRuleMapper;
  private final GroupBuyActivityMapper groupBuyActivityMapper;
  private final FlashPromotionMapper flashPromotionMapper;
  private final FlashPromotionItemMapper flashPromotionItemMapper;

  public PromotionDataInitializer(
      CouponMapper couponMapper,
      FullReductionRuleMapper fullReductionRuleMapper,
      GroupBuyActivityMapper groupBuyActivityMapper,
      FlashPromotionMapper flashPromotionMapper,
      FlashPromotionItemMapper flashPromotionItemMapper) {
    this.couponMapper = couponMapper;
    this.fullReductionRuleMapper = fullReductionRuleMapper;
    this.groupBuyActivityMapper = groupBuyActivityMapper;
    this.flashPromotionMapper = flashPromotionMapper;
    this.flashPromotionItemMapper = flashPromotionItemMapper;
  }

  @Override
  public void run(String... args) {
    seed("HONOR10", "满100减10", "10", "100", "新人");
    seed("HONOR50", "满500减50", "50", "500", "满减");
    seedFullReduction("满200减30", "200", "30");
    seedGroupBuy();
    seedFlash();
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

  private void seedGroupBuy() {
    Long count = groupBuyActivityMapper.selectCount(new LambdaQueryWrapper<GroupBuyActivity>()
        .eq(GroupBuyActivity::getTitle, "2人拼团体验装"));
    if (count != null && count > 0) {
      return;
    }
    GroupBuyActivity g = new GroupBuyActivity();
    g.setProductId(1L);
    g.setSkuId(1L);
    g.setTitle("2人拼团体验装");
    g.setGroupPrice(new BigDecimal("79.00"));
    g.setOriginalPrice(new BigDecimal("99.00"));
    g.setRequiredMembers(2);
    g.setHoursToExpire(24);
    g.setStartTime(LocalDateTime.now().minusDays(1));
    g.setEndTime(LocalDateTime.now().plusDays(30));
    g.setStatus(1);
    groupBuyActivityMapper.insert(g);
  }

  private void seedFlash() {
    Long count = flashPromotionMapper.selectCount(new LambdaQueryWrapper<FlashPromotion>()
        .eq(FlashPromotion::getTitle, "入门限时购"));
    if (count != null && count > 0) {
      return;
    }
    FlashPromotion promo = new FlashPromotion();
    promo.setTitle("入门限时购");
    promo.setStartTime(LocalDateTime.now().minusHours(1));
    promo.setEndTime(LocalDateTime.now().plusDays(7));
    promo.setStatus(1);
    flashPromotionMapper.insert(promo);
    FlashPromotionItem item = new FlashPromotionItem();
    item.setPromotionId(promo.getId());
    item.setSkuId(1L);
    item.setProductId(1L);
    item.setFlashPrice(new BigDecimal("59.00"));
    item.setStockLimit(50);
    item.setSoldCount(0);
    flashPromotionItemMapper.insert(item);
  }
}
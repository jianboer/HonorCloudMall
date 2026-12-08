package com.honorcloudmall.product.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Banner;
import com.honorcloudmall.product.mapper.BannerMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BannerDataInitializer implements CommandLineRunner {
  private final BannerMapper bannerMapper;

  public BannerDataInitializer(BannerMapper bannerMapper) {
    this.bannerMapper = bannerMapper;
  }

  @Override
  public void run(String... args) {
    if (bannerMapper.selectCount(null) > 0) {
      return;
    }
    insert("荣耀新品季", "https://placehold.co/1200x360?text=Honor+Sale", "/");
    insert("数码好物", "https://placehold.co/1200x360?text=Digital", "/");
  }

  private void insert(String title, String image, String link) {
    Banner b = new Banner();
    b.setTitle(title);
    b.setImageUrl(image);
    b.setLinkUrl(link);
    b.setSortOrder(0);
    b.setStatus(1);
    bannerMapper.insert(b);
  }
}
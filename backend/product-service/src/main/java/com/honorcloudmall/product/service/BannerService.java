package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Banner;
import com.honorcloudmall.product.dto.BannerSaveRequest;
import com.honorcloudmall.product.mapper.BannerMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BannerService {
  private final BannerMapper bannerMapper;

  public BannerService(BannerMapper bannerMapper) {
    this.bannerMapper = bannerMapper;
  }

  public List<Banner> activeList() {
    return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
        .eq(Banner::getStatus, 1).orderByAsc(Banner::getSortOrder));
  }

  public Long save(BannerSaveRequest request) {
    Banner banner = new Banner();
    banner.setTitle(request.title());
    banner.setImageUrl(request.imageUrl());
    banner.setLinkUrl(request.linkUrl() != null ? request.linkUrl() : "");
    banner.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 0);
    banner.setStatus(1);
    bannerMapper.insert(banner);
    return banner.getId();
  }
}
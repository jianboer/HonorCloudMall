package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.product.service.*;

import com.honorcloudmall.product.service.BannerService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Banner;
import com.honorcloudmall.product.dto.BannerSaveRequest;
import com.honorcloudmall.product.mapper.BannerMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BannerServiceImpl implements BannerService {
  private final BannerMapper bannerMapper;

  public BannerServiceImpl(BannerMapper bannerMapper) {
    this.bannerMapper = bannerMapper;
  }

  public List<Banner> activeList(Long shopId) {
    LambdaQueryWrapper<Banner> qw = new LambdaQueryWrapper<Banner>()
        .eq(Banner::getStatus, 1).orderByAsc(Banner::getSortOrder);
    if (shopId != null) {
      qw.eq(Banner::getShopId, shopId);
    } else {
      qw.eq(Banner::getShopId, 0L);
    }
    return bannerMapper.selectList(qw);
  }

  public Long save(BannerSaveRequest request, Long shopId) {
    Banner banner = new Banner();
    banner.setShopId(shopId != null ? shopId : 0L);
    banner.setTitle(request.title());
    banner.setImageUrl(request.imageUrl());
    banner.setLinkUrl(request.linkUrl() != null ? request.linkUrl() : "");
    banner.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 0);
    banner.setStatus(1);
    bannerMapper.insert(banner);
    return banner.getId();
  }
}
package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.product.service.*;

import com.honorcloudmall.product.service.BrandFollowService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.BrandFollow;
import com.honorcloudmall.product.mapper.BrandFollowMapper;
import com.honorcloudmall.product.mapper.BrandMapper;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BrandFollowServiceImpl implements BrandFollowService {
  private final BrandFollowMapper brandFollowMapper;
  private final BrandMapper brandMapper;

  public BrandFollowServiceImpl(BrandFollowMapper brandFollowMapper, BrandMapper brandMapper) {
    this.brandFollowMapper = brandFollowMapper;
    this.brandMapper = brandMapper;
  }

  public void follow(Long userId, Long brandId) {
    Long exists = brandFollowMapper.selectCount(new LambdaQueryWrapper<BrandFollow>()
        .eq(BrandFollow::getUserId, userId)
        .eq(BrandFollow::getBrandId, brandId));
    if (exists != null && exists > 0) {
      return;
    }
    BrandFollow row = new BrandFollow();
    row.setUserId(userId);
    row.setBrandId(brandId);
    brandFollowMapper.insert(row);
  }

  public void unfollow(Long userId, Long brandId) {
    brandFollowMapper.delete(new LambdaQueryWrapper<BrandFollow>()
        .eq(BrandFollow::getUserId, userId)
        .eq(BrandFollow::getBrandId, brandId));
  }

  public List<Brand> followedBrands(Long userId) {
    List<BrandFollow> rows = brandFollowMapper.selectList(new LambdaQueryWrapper<BrandFollow>()
        .eq(BrandFollow::getUserId, userId)
        .orderByDesc(BrandFollow::getCreatedAt));
    List<Brand> brands = new ArrayList<>();
    for (BrandFollow row : rows) {
      Brand brand = brandMapper.selectById(row.getBrandId());
      if (brand != null) {
        brands.add(brand);
      }
    }
    return brands;
  }

  public boolean isFollowing(Long userId, Long brandId) {
    Long count = brandFollowMapper.selectCount(new LambdaQueryWrapper<BrandFollow>()
        .eq(BrandFollow::getUserId, userId)
        .eq(BrandFollow::getBrandId, brandId));
    return count != null && count > 0;
  }
}
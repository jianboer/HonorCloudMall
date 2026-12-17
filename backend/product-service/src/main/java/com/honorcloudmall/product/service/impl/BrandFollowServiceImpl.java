package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.BrandFollow;
import com.honorcloudmall.product.mapper.BrandFollowMapper;
import com.honorcloudmall.product.mapper.BrandMapper;
import com.honorcloudmall.product.service.BrandFollowService;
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

  @Override
  public void follow(Long userId, Long brandId) {
    if (brandFollowMapper.countByUserAndBrand(userId, brandId) > 0) {
      return;
    }
    BrandFollow row = new BrandFollow();
    row.setUserId(userId);
    row.setBrandId(brandId);
    brandFollowMapper.insert(row);
  }

  @Override
  public void unfollow(Long userId, Long brandId) {
    brandFollowMapper.deleteByUserAndBrand(userId, brandId);
  }

  @Override
  public List<Brand> followedBrands(Long userId) {
    List<BrandFollow> rows = brandFollowMapper.selectByUserOrdered(userId);
    List<Brand> brands = new ArrayList<>();
    for (BrandFollow row : rows) {
      Brand brand = brandMapper.selectById(row.getBrandId());
      if (brand != null) {
        brands.add(brand);
      }
    }
    return brands;
  }

  @Override
  public boolean isFollowing(Long userId, Long brandId) {
    return brandFollowMapper.countByUserAndBrand(userId, brandId) > 0;
  }
}
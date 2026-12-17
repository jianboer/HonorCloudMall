package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.BrandFollow;
import com.honorcloudmall.product.mapper.BrandFollowMapper;
import com.honorcloudmall.product.mapper.BrandMapper;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

public interface BrandFollowService {
  public void follow(Long userId, Long brandId);
  public void unfollow(Long userId, Long brandId);
  public List<Brand> followedBrands(Long userId);
  public boolean isFollowing(Long userId, Long brandId);
}

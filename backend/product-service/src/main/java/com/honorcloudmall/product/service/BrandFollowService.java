package com.honorcloudmall.product.service;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.BrandFollow;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

public interface BrandFollowService {
  void follow(Long userId, Long brandId);

  void unfollow(Long userId, Long brandId);

  List<Brand> followedBrands(Long userId);

  boolean isFollowing(Long userId, Long brandId);
}

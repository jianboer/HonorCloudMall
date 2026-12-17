package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.domain.ShopFollow;
import com.honorcloudmall.product.mapper.ShopFollowMapper;
import com.honorcloudmall.product.mapper.ShopMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

public interface ShopFollowService {
  public void follow(Long userId, Long shopId);
  public void unfollow(Long userId, Long shopId);
  public List<Shop> listShops(Long userId);
}

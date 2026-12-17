package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.product.service.*;

import com.honorcloudmall.product.service.ShopFollowService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.domain.ShopFollow;
import com.honorcloudmall.product.mapper.ShopFollowMapper;
import com.honorcloudmall.product.mapper.ShopMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ShopFollowServiceImpl implements ShopFollowService {
  private final ShopFollowMapper followMapper;
  private final ShopMapper shopMapper;

  public ShopFollowServiceImpl(ShopFollowMapper followMapper, ShopMapper shopMapper) {
    this.followMapper = followMapper;
    this.shopMapper = shopMapper;
  }

  public void follow(Long userId, Long shopId) {
    Long count = followMapper.selectCount(new LambdaQueryWrapper<ShopFollow>()
        .eq(ShopFollow::getUserId, userId).eq(ShopFollow::getShopId, shopId));
    if (count > 0) {
      return;
    }
    ShopFollow row = new ShopFollow();
    row.setUserId(userId);
    row.setShopId(shopId);
    row.setCreatedAt(LocalDateTime.now());
    followMapper.insert(row);
  }

  public void unfollow(Long userId, Long shopId) {
    followMapper.delete(new LambdaQueryWrapper<ShopFollow>()
        .eq(ShopFollow::getUserId, userId).eq(ShopFollow::getShopId, shopId));
  }

  public List<Shop> listShops(Long userId) {
    List<ShopFollow> follows = followMapper.selectList(new LambdaQueryWrapper<ShopFollow>()
        .eq(ShopFollow::getUserId, userId).orderByDesc(ShopFollow::getId));
    if (follows.isEmpty()) {
      return List.of();
    }
    List<Long> ids = follows.stream().map(ShopFollow::getShopId).distinct().toList();
    return shopMapper.selectBatchIds(ids);
  }
}
package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.identity.service.*;

import com.honorcloudmall.identity.service.FavoriteService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.domain.UserFavorite;
import com.honorcloudmall.identity.mapper.UserFavoriteMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FavoriteServiceImpl implements FavoriteService {
  private final UserFavoriteMapper favoriteMapper;

  public FavoriteServiceImpl(UserFavoriteMapper favoriteMapper) {
    this.favoriteMapper = favoriteMapper;
  }

  public List<UserFavorite> list(Long userId) {
    return favoriteMapper.selectList(new LambdaQueryWrapper<UserFavorite>()
        .eq(UserFavorite::getUserId, userId).orderByDesc(UserFavorite::getId));
  }

  public void add(Long userId, Long productId) {
    Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<UserFavorite>()
        .eq(UserFavorite::getUserId, userId).eq(UserFavorite::getProductId, productId));
    if (count > 0) {
      return;
    }
    UserFavorite fav = new UserFavorite();
    fav.setUserId(userId);
    fav.setProductId(productId);
    favoriteMapper.insert(fav);
  }

  public void remove(Long userId, Long productId) {
    favoriteMapper.delete(new LambdaQueryWrapper<UserFavorite>()
        .eq(UserFavorite::getUserId, userId).eq(UserFavorite::getProductId, productId));
  }
}
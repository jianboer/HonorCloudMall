package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.identity.domain.UserFavorite;
import com.honorcloudmall.identity.mapper.UserFavoriteMapper;
import com.honorcloudmall.identity.service.FavoriteService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FavoriteServiceImpl implements FavoriteService {
  private final UserFavoriteMapper favoriteMapper;

  public FavoriteServiceImpl(UserFavoriteMapper favoriteMapper) {
    this.favoriteMapper = favoriteMapper;
  }

  @Override
  public List<UserFavorite> list(Long userId) {
    return favoriteMapper.selectByUserId(userId);
  }

  @Override
  public void add(Long userId, Long productId) {
    if (favoriteMapper.countByUserIdAndProductId(userId, productId) > 0) {
      return;
    }
    UserFavorite fav = new UserFavorite();
    fav.setUserId(userId);
    fav.setProductId(productId);
    favoriteMapper.insert(fav);
  }

  @Override
  public void remove(Long userId, Long productId) {
    favoriteMapper.deleteByUserIdAndProductId(userId, productId);
  }
}
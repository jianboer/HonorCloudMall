package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.domain.UserFavorite;
import java.util.List;

public interface FavoriteService {

  List<UserFavorite> list(Long userId);

  void add(Long userId, Long productId);

  void remove(Long userId, Long productId);
}
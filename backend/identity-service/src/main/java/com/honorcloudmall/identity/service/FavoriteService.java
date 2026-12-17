package com.honorcloudmall.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.domain.UserFavorite;
import com.honorcloudmall.identity.mapper.UserFavoriteMapper;
import java.util.List;
import org.springframework.stereotype.Service;

public interface FavoriteService {
  public List<UserFavorite> list(Long userId);
  public void add(Long userId, Long productId);
  public void remove(Long userId, Long productId);
}

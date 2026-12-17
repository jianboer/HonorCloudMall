package com.honorcloudmall.product.service;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.domain.ShopFollow;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

public interface ShopFollowService {
  void follow(Long userId, Long shopId);

  void unfollow(Long userId, Long shopId);

  List<Shop> listShops(Long userId);
}

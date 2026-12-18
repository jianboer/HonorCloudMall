package com.honorcloudmall.trade.service;

import com.honorcloudmall.trade.domain.CartItem;
import com.honorcloudmall.trade.dto.CartAddRequest;
import com.honorcloudmall.trade.dto.CartLineDto;
import java.util.List;

/** 购物车领域服务，独立于订单主流程。 */
public interface CartService {
  void addCart(Long userId, Long skuId, int quantity);
  void updateCart(Long userId, Long skuId, int quantity);
  void removeCart(Long userId, Long skuId);
  void mergeCart(Long userId, List<CartAddRequest> lines);
  List<CartItem> cart(Long userId);
  int cartCount(Long userId);
  List<CartLineDto> cartDetails(Long userId);

  /** 下单成功后清空已结算的购物车条目；skuIds 为空则清空全部。 */
  void clearCart(Long userId, List<Long> skuIds);
}

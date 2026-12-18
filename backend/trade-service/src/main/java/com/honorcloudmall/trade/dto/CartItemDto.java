package com.honorcloudmall.trade.dto;

import com.honorcloudmall.trade.domain.CartItem;

/** 购物车项对外 DTO：隐藏内部 userId。 */
public record CartItemDto(Long id, Long skuId, Integer quantity) {

  public static CartItemDto from(CartItem c) {
    if (c == null) {
      return null;
    }
    return new CartItemDto(c.getId(), c.getSkuId(), c.getQuantity());
  }
}

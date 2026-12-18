package com.honorcloudmall.trade.dto;

import com.honorcloudmall.trade.domain.OrderItem;
import java.math.BigDecimal;

/** 订单明细对外 DTO：隐藏内部 orderId。 */
public record OrderItemDto(
    Long id,
    Long skuId,
    String productName,
    String skuName,
    BigDecimal price,
    Integer quantity,
    Long shopId,
    Integer specSwapped) {

  public static OrderItemDto from(OrderItem item) {
    if (item == null) {
      return null;
    }
    return new OrderItemDto(
        item.getId(),
        item.getSkuId(),
        item.getProductName(),
        item.getSkuName(),
        item.getPrice(),
        item.getQuantity(),
        item.getShopId(),
        item.getSpecSwapped());
  }
}

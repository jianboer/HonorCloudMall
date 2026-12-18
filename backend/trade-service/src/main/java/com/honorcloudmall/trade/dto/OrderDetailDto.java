package com.honorcloudmall.trade.dto;

import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.domain.OrderItem;
import java.util.List;

/** 订单详情对外 DTO：由实体装配，对外仅暴露脱敏后的展示字段。 */
public record OrderDetailDto(OrderDto order, List<OrderItemDto> items) {

  public static OrderDetailDto of(Order order, List<OrderItem> items) {
    return new OrderDetailDto(
        OrderDto.from(order),
        items.stream().map(OrderItemDto::from).toList());
  }
}

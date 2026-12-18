package com.honorcloudmall.trade.dto;

import com.honorcloudmall.trade.domain.OrderStatusLog;
import java.time.LocalDateTime;

/** 订单状态日志对外 DTO。 */
public record OrderStatusLogDto(
    Long id,
    Long orderId,
    String fromStatus,
    String toStatus,
    String operator,
    String note,
    LocalDateTime createdAt) {

  public static OrderStatusLogDto from(OrderStatusLog log) {
    if (log == null) {
      return null;
    }
    return new OrderStatusLogDto(
        log.getId(),
        log.getOrderId(),
        log.getFromStatus(),
        log.getToStatus(),
        log.getOperator(),
        log.getNote(),
        log.getCreatedAt());
  }
}

package com.honorcloudmall.trade.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DuplicateHitDto(
    Long orderId,
    String orderNo,
    String status,
    Long skuId,
    String productName,
    String skuName,
    Integer quantity,
    BigDecimal price,
    LocalDateTime orderedAt,
    String matchType,
    String suggestion) {}

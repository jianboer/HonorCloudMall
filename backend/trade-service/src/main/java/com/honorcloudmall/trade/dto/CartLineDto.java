package com.honorcloudmall.trade.dto;

import java.math.BigDecimal;

public record CartLineDto(
    Long skuId,
    Integer quantity,
    String skuName,
    BigDecimal price,
    String productName,
    boolean valid,
    String invalidReason) {}
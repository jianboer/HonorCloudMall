package com.honorcloudmall.trade.dto;

import java.math.BigDecimal;

public record SpecSwapOptionDto(
    Long skuId,
    String skuName,
    BigDecimal price,
    Integer stock,
    boolean current,
    boolean eligible,
    String hint) {}

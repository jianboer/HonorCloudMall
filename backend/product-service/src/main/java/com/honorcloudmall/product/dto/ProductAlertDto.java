package com.honorcloudmall.product.dto;

import java.math.BigDecimal;

public record ProductAlertDto(
    Long id,
    Long productId,
    String productName,
    String alertType,
    BigDecimal baselinePrice,
    BigDecimal targetPrice,
    Integer notified) {}
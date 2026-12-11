package com.honorcloudmall.product.dto;

import java.math.BigDecimal;

public record HesitationProductDto(
    Long id,
    String name,
    String subtitle,
    String coverUrl,
    BigDecimal minPrice,
    Integer salesCount,
    int viewCount,
    String decisionHint) {}

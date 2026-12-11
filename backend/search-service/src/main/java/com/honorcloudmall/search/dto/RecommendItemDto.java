package com.honorcloudmall.search.dto;

import java.math.BigDecimal;

public record RecommendItemDto(
    Long productId,
    String name,
    String subtitle,
    BigDecimal minPrice,
    Integer salesCount,
    String coverUrl,
    String reason,
    String channel,
    double score) {}

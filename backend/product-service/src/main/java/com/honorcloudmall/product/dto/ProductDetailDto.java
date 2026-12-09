package com.honorcloudmall.product.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductDetailDto(
    Long id,
    Long categoryId,
    Long shopId,
    String name,
    String subtitle,
    String coverUrl,
    BigDecimal minPrice,
    Integer salesCount,
    List<SkuDto> skus) {}
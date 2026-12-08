package com.honorcloudmall.product.dto;

import java.util.List;

public record ProductDetailDto(
    Long id,
    Long categoryId,
    String name,
    String subtitle,
    String coverUrl,
    List<SkuDto> skus
) {}
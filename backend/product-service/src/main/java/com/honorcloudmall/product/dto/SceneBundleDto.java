package com.honorcloudmall.product.dto;

import java.math.BigDecimal;
import java.util.List;

public record SceneBundleDto(
    Long id,
    String code,
    String title,
    String subtitle,
    String coverUrl,
    BigDecimal bundlePrice,
    List<SceneBundleItemDto> items) {}
package com.honorcloudmall.product.dto;

import java.math.BigDecimal;

public record SkuDto(Long id, Long productId, String skuName, BigDecimal price, String attrsJson) {}
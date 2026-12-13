package com.honorcloudmall.product.dto;

public record SkuChoiceStatDto(
    Long skuId,
    String skuName,
    int orderSharePercent,
    boolean hotPick,
    String hint) {}

package com.honorcloudmall.search.dto;

import java.math.BigDecimal;

/** 结算页强相关推荐，可直接加购 */
public record CheckoutRelatedItemDto(
    Long productId,
    Long skuId,
    String skuName,
    String name,
    String coverUrl,
    BigDecimal price,
    String reason,
    String channel,
    double score) {}

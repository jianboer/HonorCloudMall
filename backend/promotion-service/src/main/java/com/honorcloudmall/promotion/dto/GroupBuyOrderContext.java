package com.honorcloudmall.promotion.dto;

import java.math.BigDecimal;

public record GroupBuyOrderContext(
    Long teamId,
    Long activityId,
    Long skuId,
    Long productId,
    BigDecimal groupPrice,
    String title) {}
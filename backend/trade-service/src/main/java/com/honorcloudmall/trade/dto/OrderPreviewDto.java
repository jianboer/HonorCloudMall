package com.honorcloudmall.trade.dto;

import java.math.BigDecimal;

public record OrderPreviewDto(
    BigDecimal goodsTotal,
    BigDecimal couponDiscount,
    BigDecimal fullReductionDiscount,
    BigDecimal shippingFee,
    BigDecimal pointsDiscount,
    BigDecimal tradeInDiscount,
    BigDecimal payAmount,
    boolean freeShipping,
    int shopCount,
    BigDecimal freeShippingThreshold,
    BigDecimal freeShippingGap,
    BigDecimal flexDeliveryDiscount) {}

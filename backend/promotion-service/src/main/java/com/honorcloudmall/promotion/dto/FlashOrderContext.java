package com.honorcloudmall.promotion.dto;

import java.math.BigDecimal;

/** 供 trade-service 创建限时购订单 */
public record FlashOrderContext(
    Long flashItemId,
    Long promotionId,
    Long skuId,
    Long productId,
    String title,
    BigDecimal flashPrice) {}
package com.honorcloudmall.promotion.dto;

import java.math.BigDecimal;

/** 供 trade-service 创建秒杀订单 */
public record SeckillOrderContext(
    Long activityId,
    Long skuId,
    String title,
    BigDecimal seckillPrice) {}
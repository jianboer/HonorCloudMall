package com.honorcloudmall.trade.dto;

import java.math.BigDecimal;

public record MerchantStatsDto(
    long orderCount,
    long waitShipCount,
    long paidCount,
    long completedCount,
    BigDecimal revenue,
    long productSkuSold) {}
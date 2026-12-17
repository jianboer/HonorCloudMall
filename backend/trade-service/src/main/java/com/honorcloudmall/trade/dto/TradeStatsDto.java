package com.honorcloudmall.trade.dto;

public record TradeStatsDto(
    long orderCount,
    long createdCount,
    long paidCount,
    long shippedCount,
    long completedCount) {}
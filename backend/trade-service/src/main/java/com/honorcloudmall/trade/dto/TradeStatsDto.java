package com.honorcloudmall.trade.dto;

public record TradeStatsDto(long orderCount, long paidCount, long shippedCount, long completedCount) {}
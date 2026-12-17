package com.honorcloudmall.trade.dto;

public record RobustnessStatsDto(
    long outboxPending,
    long outboxDead,
    long payPostPending,
    long payPostDead) {}
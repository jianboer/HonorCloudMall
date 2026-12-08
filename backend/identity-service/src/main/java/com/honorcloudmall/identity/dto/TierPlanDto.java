package com.honorcloudmall.identity.dto;

import java.math.BigDecimal;

public record TierPlanDto(
    String tier,
    String title,
    BigDecimal earnRate,
    int pointsCost,
    BigDecimal walletCost,
    String perks) {}
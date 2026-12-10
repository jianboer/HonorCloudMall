package com.honorcloudmall.trade.dto;

import jakarta.validation.constraints.NotBlank;

public record TradeInQuoteRequest(
    @NotBlank String deviceModel,
    @NotBlank String conditionGrade,
    Boolean hasDamage) {}
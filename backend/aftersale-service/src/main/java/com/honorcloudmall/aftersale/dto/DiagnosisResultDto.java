package com.honorcloudmall.aftersale.dto;

public record DiagnosisResultDto(
    String faultType,
    String suggestedReason,
    String refundType,
    CreateAfterSaleRequest draft) {}
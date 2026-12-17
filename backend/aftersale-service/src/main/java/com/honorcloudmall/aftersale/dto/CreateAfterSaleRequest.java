package com.honorcloudmall.aftersale.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record CreateAfterSaleRequest(
    @NotBlank String orderNo,
    @NotBlank String reason,
    String refundType,
    BigDecimal refundAmount) {}
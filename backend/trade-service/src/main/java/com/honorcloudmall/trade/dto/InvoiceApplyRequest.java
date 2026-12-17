package com.honorcloudmall.trade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InvoiceApplyRequest(
    @NotNull Long orderId,
    @NotBlank String title,
    String taxNo) {}
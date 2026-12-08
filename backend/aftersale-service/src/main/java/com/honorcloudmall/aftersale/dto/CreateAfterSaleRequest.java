package com.honorcloudmall.aftersale.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateAfterSaleRequest(@NotBlank String orderNo, @NotBlank String reason) {}
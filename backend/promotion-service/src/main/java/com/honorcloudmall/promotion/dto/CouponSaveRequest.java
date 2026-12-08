package com.honorcloudmall.promotion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CouponSaveRequest(
    @NotBlank String code,
    @NotBlank String title,
    @NotNull BigDecimal discountAmount,
    @NotNull BigDecimal minAmount,
    String category
) {}
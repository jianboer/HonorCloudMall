package com.honorcloudmall.promotion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponSaveRequest(
    @NotBlank String code,
    @NotBlank String title,
    @NotNull BigDecimal discountAmount,
    @NotNull BigDecimal minAmount,
    String category,
    LocalDateTime startTime,
    LocalDateTime endTime
) {}
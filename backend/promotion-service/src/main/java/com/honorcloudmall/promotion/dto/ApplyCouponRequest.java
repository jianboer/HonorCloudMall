package com.honorcloudmall.promotion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ApplyCouponRequest(@NotBlank String code, @NotNull BigDecimal orderAmount) {}
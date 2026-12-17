package com.honorcloudmall.promotion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SeckillSaveRequest(
    @NotNull Long skuId,
    @NotBlank String title,
    @NotNull BigDecimal seckillPrice,
    @NotNull Integer stockLimit,
    @NotNull LocalDateTime startTime,
    @NotNull LocalDateTime endTime
) {}
package com.honorcloudmall.promotion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record FlashPromotionSaveRequest(
    @NotBlank String title,
    @NotNull LocalDateTime startTime,
    @NotNull LocalDateTime endTime,
    @NotNull List<Item> items) {
  public record Item(
      @NotNull Long skuId,
      Long productId,
      @NotNull BigDecimal flashPrice,
      @NotNull Integer stockLimit) {}
}
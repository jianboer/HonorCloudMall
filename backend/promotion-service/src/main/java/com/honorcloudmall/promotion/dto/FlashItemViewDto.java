package com.honorcloudmall.promotion.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FlashItemViewDto(
    Long itemId,
    Long promotionId,
    String promotionTitle,
    Long skuId,
    Long productId,
    BigDecimal flashPrice,
    Integer stockLeft,
    LocalDateTime endTime) {}
package com.honorcloudmall.promotion.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponMineItem(
    String code,
    String title,
    String category,
    BigDecimal discountAmount,
    BigDecimal minAmount,
    String claimStatus,
    LocalDateTime claimedAt,
    String usedOrderNo) {}
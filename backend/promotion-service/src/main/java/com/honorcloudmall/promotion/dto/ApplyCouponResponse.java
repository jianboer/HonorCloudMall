package com.honorcloudmall.promotion.dto;

import java.math.BigDecimal;

public record ApplyCouponResponse(String code, String title, BigDecimal discountAmount, BigDecimal payAmount) {}
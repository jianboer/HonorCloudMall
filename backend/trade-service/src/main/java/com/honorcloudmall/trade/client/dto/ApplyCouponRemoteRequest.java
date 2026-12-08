package com.honorcloudmall.trade.client.dto;

import java.math.BigDecimal;

public record ApplyCouponRemoteRequest(Long userId, String code, BigDecimal orderAmount) {}
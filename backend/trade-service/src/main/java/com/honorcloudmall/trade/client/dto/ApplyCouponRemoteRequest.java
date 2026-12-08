package com.honorcloudmall.trade.client.dto;

import java.math.BigDecimal;

public record ApplyCouponRemoteRequest(String code, BigDecimal orderAmount) {}
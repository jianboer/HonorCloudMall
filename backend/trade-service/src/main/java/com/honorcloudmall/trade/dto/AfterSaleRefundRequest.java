package com.honorcloudmall.trade.dto;

import java.math.BigDecimal;

public record AfterSaleRefundRequest(String orderNo, BigDecimal refundAmount, String refundType) {}
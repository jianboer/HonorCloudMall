package com.honorcloudmall.trade.dto;

public record DirectOrderRequest(
    Long skuId,
    Integer quantity,
    String couponCode,
    Long addressId,
    String remark,
    Integer pointsToUse,
    String invoiceTitle,
    String invoiceTaxNo,
    Long tradeInQuoteId) {}
package com.honorcloudmall.trade.dto;

public record CreateOrderRequest(
    String couponCode,
    Long addressId,
    String remark,
    Integer pointsToUse,
    String invoiceTitle,
    String invoiceTaxNo) {}
package com.honorcloudmall.trade.dto;

import java.util.List;

public record CreateOrderRequest(
    String couponCode,
    Long addressId,
    String remark,
    Integer pointsToUse,
    String invoiceTitle,
    String invoiceTaxNo,
    List<Long> skuIds,
    Long tradeInQuoteId,
    Boolean giftMode,
    String giftMessage,
    Boolean hidePriceOnReceipt,
    String deliveryPreference,
    Boolean lateCompensation,
    String preferredDeliveryDate) {}

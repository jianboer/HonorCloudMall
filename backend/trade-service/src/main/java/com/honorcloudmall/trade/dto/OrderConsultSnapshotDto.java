package com.honorcloudmall.trade.dto;

import java.math.BigDecimal;

/** 客服接单时展示的订单/物流快照 */
public record OrderConsultSnapshotDto(
    Long orderId,
    String orderNo,
    String orderStatus,
    String trackingNo,
    String shippingCompany,
    String logisticsLatest,
    String receiverSummary,
    BigDecimal payAmount) {}
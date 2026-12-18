package com.honorcloudmall.trade.dto;

import com.honorcloudmall.trade.domain.Order;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 订单对外展示 DTO：隐藏内部 userId，脱敏收货手机号与发票税号。 */
public record OrderDto(
    Long id,
    String orderNo,
    BigDecimal totalAmount,
    BigDecimal discountAmount,
    BigDecimal payAmount,
    String couponCode,
    String status,
    String receiverName,
    String receiverPhone,
    String receiverAddress,
    String remark,
    String shippingCompany,
    String trackingNo,
    LocalDateTime createdAt,
    LocalDateTime paidAt,
    LocalDateTime shippedAt,
    LocalDateTime completedAt,
    BigDecimal shippingFee,
    Integer pointsUsed,
    LocalDateTime expireAt,
    String invoiceTitle,
    String invoiceTaxNo,
    Long tradeInQuoteId,
    BigDecimal tradeInDeduct,
    Integer giftMode,
    String giftMessage,
    Integer hidePriceOnReceipt,
    String deliveryPreference,
    Integer lateCompensation,
    BigDecimal flexDeliveryDiscount,
    LocalDate preferredDeliveryDate) {

  public static OrderDto from(Order o) {
    if (o == null) {
      return null;
    }
    return new OrderDto(
        o.getId(),
        o.getOrderNo(),
        o.getTotalAmount(),
        o.getDiscountAmount(),
        o.getPayAmount(),
        o.getCouponCode(),
        o.getStatus(),
        o.getReceiverName(),
        MaskUtils.maskPhone(o.getReceiverPhone()),
        o.getReceiverAddress(),
        o.getRemark(),
        o.getShippingCompany(),
        o.getTrackingNo(),
        o.getCreatedAt(),
        o.getPaidAt(),
        o.getShippedAt(),
        o.getCompletedAt(),
        o.getShippingFee(),
        o.getPointsUsed(),
        o.getExpireAt(),
        o.getInvoiceTitle(),
        MaskUtils.maskTaxNo(o.getInvoiceTaxNo()),
        o.getTradeInQuoteId(),
        o.getTradeInDeduct(),
        o.getGiftMode(),
        o.getGiftMessage(),
        o.getHidePriceOnReceipt(),
        o.getDeliveryPreference(),
        o.getLateCompensation(),
        o.getFlexDeliveryDiscount(),
        o.getPreferredDeliveryDate());
  }
}

package com.honorcloudmall.trade.dto;

import com.honorcloudmall.trade.domain.InvoiceRecord;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 发票记录对外 DTO：隐藏内部 userId，脱敏税号。 */
public record InvoiceRecordDto(
    Long id,
    Long orderId,
    String orderNo,
    String title,
    String taxNo,
    BigDecimal amount,
    String invoiceType,
    String status,
    LocalDateTime issuedAt,
    LocalDateTime createdAt) {

  public static InvoiceRecordDto from(InvoiceRecord r) {
    if (r == null) {
      return null;
    }
    return new InvoiceRecordDto(
        r.getId(),
        r.getOrderId(),
        r.getOrderNo(),
        r.getTitle(),
        MaskUtils.maskTaxNo(r.getTaxNo()),
        r.getAmount(),
        r.getInvoiceType(),
        r.getStatus(),
        r.getIssuedAt(),
        r.getCreatedAt());
  }
}

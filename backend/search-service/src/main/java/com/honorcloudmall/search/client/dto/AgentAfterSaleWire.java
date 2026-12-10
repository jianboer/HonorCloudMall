package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;

public class AgentAfterSaleWire {
  private Long id;
  private String orderNo;
  private String status;
  private String reason;
  private BigDecimal refundAmount;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getOrderNo() { return orderNo; }
  public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getReason() { return reason; }
  public void setReason(String reason) { this.reason = reason; }
  public BigDecimal getRefundAmount() { return refundAmount; }
  public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
}
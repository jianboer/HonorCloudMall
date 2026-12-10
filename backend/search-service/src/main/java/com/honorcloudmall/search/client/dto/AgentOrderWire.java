package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;

public class AgentOrderWire {
  private Long id;
  private String orderNo;
  private String status;
  private BigDecimal payAmount;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getOrderNo() { return orderNo; }
  public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public BigDecimal getPayAmount() { return payAmount; }
  public void setPayAmount(BigDecimal payAmount) { this.payAmount = payAmount; }
}
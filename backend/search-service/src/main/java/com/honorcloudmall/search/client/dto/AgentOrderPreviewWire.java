package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;

public class AgentOrderPreviewWire {
  private BigDecimal payAmount;
  private BigDecimal shippingFee;
  private Integer itemCount;

  public BigDecimal getPayAmount() { return payAmount; }
  public void setPayAmount(BigDecimal payAmount) { this.payAmount = payAmount; }
  public BigDecimal getShippingFee() { return shippingFee; }
  public void setShippingFee(BigDecimal shippingFee) { this.shippingFee = shippingFee; }
  public Integer getItemCount() { return itemCount; }
  public void setItemCount(Integer itemCount) { this.itemCount = itemCount; }
}
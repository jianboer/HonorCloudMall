package com.honorcloudmall.trade.client.dto;

import java.math.BigDecimal;

public class ApplyCouponRemoteResponse {
  private String code;
  private String title;
  private BigDecimal discountAmount;
  private BigDecimal payAmount;

  public String getCode() { return code; }
  public void setCode(String code) { this.code = code; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public BigDecimal getDiscountAmount() { return discountAmount; }
  public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
  public BigDecimal getPayAmount() { return payAmount; }
  public void setPayAmount(BigDecimal payAmount) { this.payAmount = payAmount; }
}
package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AgentCouponWire {
  private Long id;
  private String code;
  private String title;
  private BigDecimal discountAmount;
  private BigDecimal minAmount;
  private LocalDateTime endTime;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getCode() { return code; }
  public void setCode(String code) { this.code = code; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public BigDecimal getDiscountAmount() { return discountAmount; }
  public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
  public BigDecimal getMinAmount() { return minAmount; }
  public void setMinAmount(BigDecimal minAmount) { this.minAmount = minAmount; }
  public LocalDateTime getEndTime() { return endTime; }
  public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
}
package com.honorcloudmall.search.client.dto;

public class AgentTradeStatsWire {
  private Long orderCount;
  private Long createdCount;
  private Long paidCount;
  private Long shippedCount;
  private Long completedCount;

  public Long getOrderCount() { return orderCount; }
  public void setOrderCount(Long orderCount) { this.orderCount = orderCount; }
  public Long getCreatedCount() { return createdCount; }
  public void setCreatedCount(Long createdCount) { this.createdCount = createdCount; }
  public Long getPaidCount() { return paidCount; }
  public void setPaidCount(Long paidCount) { this.paidCount = paidCount; }
  public Long getShippedCount() { return shippedCount; }
  public void setShippedCount(Long shippedCount) { this.shippedCount = shippedCount; }
  public Long getCompletedCount() { return completedCount; }
  public void setCompletedCount(Long completedCount) { this.completedCount = completedCount; }
}
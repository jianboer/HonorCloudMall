package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;

public class AgentMerchantStatsWire {
  private Long orderCount;
  private Long waitShipCount;
  private Long paidCount;
  private Long completedCount;
  private Long productSkuSold;
  private BigDecimal revenue;

  public Long getOrderCount() { return orderCount; }
  public void setOrderCount(Long orderCount) { this.orderCount = orderCount; }
  public Long getWaitShipCount() { return waitShipCount; }
  public void setWaitShipCount(Long waitShipCount) { this.waitShipCount = waitShipCount; }
  public Long getPaidCount() { return paidCount; }
  public void setPaidCount(Long paidCount) { this.paidCount = paidCount; }
  public Long getCompletedCount() { return completedCount; }
  public void setCompletedCount(Long completedCount) { this.completedCount = completedCount; }
  public Long getProductSkuSold() { return productSkuSold; }
  public void setProductSkuSold(Long productSkuSold) { this.productSkuSold = productSkuSold; }
  public BigDecimal getRevenue() { return revenue; }
  public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }
}
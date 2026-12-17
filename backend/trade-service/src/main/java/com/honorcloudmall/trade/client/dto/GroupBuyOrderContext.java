package com.honorcloudmall.trade.client.dto;

import java.math.BigDecimal;

public class GroupBuyOrderContext {
  private Long teamId;
  private Long activityId;
  private Long skuId;
  private Long productId;
  private BigDecimal groupPrice;
  private String title;

  public Long getTeamId() { return teamId; }
  public void setTeamId(Long teamId) { this.teamId = teamId; }
  public Long getActivityId() { return activityId; }
  public void setActivityId(Long activityId) { this.activityId = activityId; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public BigDecimal getGroupPrice() { return groupPrice; }
  public void setGroupPrice(BigDecimal groupPrice) { this.groupPrice = groupPrice; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
}
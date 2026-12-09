package com.honorcloudmall.trade.client.dto;

import java.math.BigDecimal;

public class SeckillOrderContext {
  private Long activityId;
  private Long skuId;
  private String title;
  private BigDecimal seckillPrice;

  public Long getActivityId() { return activityId; }
  public void setActivityId(Long activityId) { this.activityId = activityId; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public BigDecimal getSeckillPrice() { return seckillPrice; }
  public void setSeckillPrice(BigDecimal seckillPrice) { this.seckillPrice = seckillPrice; }
}
package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AgentSeckillWire {
  private Long id;
  private Long skuId;
  private String title;
  private BigDecimal seckillPrice;
  private Integer stockLimit;
  private Integer soldCount;
  private LocalDateTime endTime;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public BigDecimal getSeckillPrice() { return seckillPrice; }
  public void setSeckillPrice(BigDecimal seckillPrice) { this.seckillPrice = seckillPrice; }
  public Integer getStockLimit() { return stockLimit; }
  public void setStockLimit(Integer stockLimit) { this.stockLimit = stockLimit; }
  public Integer getSoldCount() { return soldCount; }
  public void setSoldCount(Integer soldCount) { this.soldCount = soldCount; }
  public LocalDateTime getEndTime() { return endTime; }
  public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
}
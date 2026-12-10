package com.honorcloudmall.search.client.dto;

public class AgentSkuStockWire {
  private Long skuId;
  private Integer available;
  private Integer locked;

  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Integer getAvailable() { return available; }
  public void setAvailable(Integer available) { this.available = available; }
  public Integer getLocked() { return locked; }
  public void setLocked(Integer locked) { this.locked = locked; }
}
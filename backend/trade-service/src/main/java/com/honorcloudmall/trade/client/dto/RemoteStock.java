package com.honorcloudmall.trade.client.dto;

public class RemoteStock {
  private Long skuId;
  private Integer available;

  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Integer getAvailable() { return available; }
  public void setAvailable(Integer available) { this.available = available; }
}
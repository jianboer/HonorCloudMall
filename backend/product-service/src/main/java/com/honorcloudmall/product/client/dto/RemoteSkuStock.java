package com.honorcloudmall.product.client.dto;

public class RemoteSkuStock {
  private Long skuId;
  private Integer available;

  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Integer getAvailable() { return available; }
  public void setAvailable(Integer available) { this.available = available; }
}
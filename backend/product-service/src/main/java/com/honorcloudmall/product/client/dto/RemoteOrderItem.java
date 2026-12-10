package com.honorcloudmall.product.client.dto;

public class RemoteOrderItem {
  private Long skuId;
  private String productName;
  private String skuName;

  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public String getProductName() { return productName; }
  public void setProductName(String productName) { this.productName = productName; }
  public String getSkuName() { return skuName; }
  public void setSkuName(String skuName) { this.skuName = skuName; }
}
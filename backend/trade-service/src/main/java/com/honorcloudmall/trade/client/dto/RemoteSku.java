package com.honorcloudmall.trade.client.dto;

import java.math.BigDecimal;

public class RemoteSku {
  private Long id;
  private Long productId;
  private String skuName;
  private BigDecimal price;
  private String attrsJson;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public String getSkuName() { return skuName; }
  public void setSkuName(String skuName) { this.skuName = skuName; }
  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }
  public String getAttrsJson() { return attrsJson; }
  public void setAttrsJson(String attrsJson) { this.attrsJson = attrsJson; }
}
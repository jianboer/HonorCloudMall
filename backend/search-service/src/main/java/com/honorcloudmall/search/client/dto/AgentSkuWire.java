package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;

public class AgentSkuWire {
  private Long id;
  private Long productId;
  private String skuName;
  private BigDecimal price;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public String getSkuName() { return skuName; }
  public void setSkuName(String skuName) { this.skuName = skuName; }
  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }
}
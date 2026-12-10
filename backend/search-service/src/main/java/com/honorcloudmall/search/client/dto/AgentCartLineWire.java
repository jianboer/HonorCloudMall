package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;

public class AgentCartLineWire {
  private Long skuId;
  private Integer quantity;
  private String skuName;
  private BigDecimal price;
  private String productName;
  private Boolean valid;
  private String invalidReason;

  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Integer getQuantity() { return quantity; }
  public void setQuantity(Integer quantity) { this.quantity = quantity; }
  public String getSkuName() { return skuName; }
  public void setSkuName(String skuName) { this.skuName = skuName; }
  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }
  public String getProductName() { return productName; }
  public void setProductName(String productName) { this.productName = productName; }
  public Boolean getValid() { return valid; }
  public void setValid(Boolean valid) { this.valid = valid; }
  public String getInvalidReason() { return invalidReason; }
  public void setInvalidReason(String invalidReason) { this.invalidReason = invalidReason; }
}
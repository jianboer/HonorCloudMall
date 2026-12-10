package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;
import java.util.List;

public class AgentProductDetailWire {
  private Long id;
  private String name;
  private String subtitle;
  private BigDecimal minPrice;
  private List<AgentSkuWire> skus;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getSubtitle() { return subtitle; }
  public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
  public BigDecimal getMinPrice() { return minPrice; }
  public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
  public List<AgentSkuWire> getSkus() { return skus; }
  public void setSkus(List<AgentSkuWire> skus) { this.skus = skus; }
}
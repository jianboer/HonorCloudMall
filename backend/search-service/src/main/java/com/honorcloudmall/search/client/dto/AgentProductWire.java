package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;

public class AgentProductWire {
  private Long id;
  private String name;
  private Integer status;
  private BigDecimal minPrice;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public Integer getStatus() { return status; }
  public void setStatus(Integer status) { this.status = status; }
  public BigDecimal getMinPrice() { return minPrice; }
  public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
}
package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;
import java.util.List;

public class AgentSceneBundleWire {
  private Long id;
  private String code;
  private String title;
  private String subtitle;
  private BigDecimal bundlePrice;
  private List<AgentSceneBundleItemWire> items;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getCode() { return code; }
  public void setCode(String code) { this.code = code; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getSubtitle() { return subtitle; }
  public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
  public BigDecimal getBundlePrice() { return bundlePrice; }
  public void setBundlePrice(BigDecimal bundlePrice) { this.bundlePrice = bundlePrice; }
  public List<AgentSceneBundleItemWire> getItems() { return items; }
  public void setItems(List<AgentSceneBundleItemWire> items) { this.items = items; }
}
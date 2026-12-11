package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;

public class RemoteProductWire {
  private Long id;
  private Long brandId;
  private Long categoryId;
  private String name;
  private String subtitle;
  private String coverUrl;
  private Integer salesCount;
  private BigDecimal minPrice;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getBrandId() { return brandId; }
  public void setBrandId(Long brandId) { this.brandId = brandId; }
  public Long getCategoryId() { return categoryId; }
  public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getSubtitle() { return subtitle; }
  public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
  public String getCoverUrl() { return coverUrl; }
  public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
  public Integer getSalesCount() { return salesCount; }
  public void setSalesCount(Integer salesCount) { this.salesCount = salesCount; }
  public BigDecimal getMinPrice() { return minPrice; }
  public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
}

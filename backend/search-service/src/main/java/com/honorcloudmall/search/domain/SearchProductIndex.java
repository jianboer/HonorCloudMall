package com.honorcloudmall.search.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 搜索索引文档（MySQL 实现，接口形态对齐 mall-search 的 EsProduct） */
@TableName("search_products")
public class SearchProductIndex {
  @TableId
  private Long productId;
  private String name;
  private String subtitle;
  private Long brandId;
  private Long categoryId;
  private Long shopId;
  private BigDecimal minPrice;
  private Integer salesCount;
  private String coverUrl;
  private LocalDateTime indexedAt;

  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getSubtitle() { return subtitle; }
  public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
  public Long getBrandId() { return brandId; }
  public void setBrandId(Long brandId) { this.brandId = brandId; }
  public Long getCategoryId() { return categoryId; }
  public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
  public Long getShopId() { return shopId; }
  public void setShopId(Long shopId) { this.shopId = shopId; }
  public BigDecimal getMinPrice() { return minPrice; }
  public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
  public Integer getSalesCount() { return salesCount; }
  public void setSalesCount(Integer salesCount) { this.salesCount = salesCount; }
  public String getCoverUrl() { return coverUrl; }
  public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
  public LocalDateTime getIndexedAt() { return indexedAt; }
  public void setIndexedAt(LocalDateTime indexedAt) { this.indexedAt = indexedAt; }
}
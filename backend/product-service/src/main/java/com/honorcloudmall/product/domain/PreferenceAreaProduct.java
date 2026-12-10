package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("preference_area_products")
public class PreferenceAreaProduct {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long areaId;
  private Long productId;
  private Integer sortOrder;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getAreaId() { return areaId; }
  public void setAreaId(Long areaId) { this.areaId = areaId; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public Integer getSortOrder() { return sortOrder; }
  public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
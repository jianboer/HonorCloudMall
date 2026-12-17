package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("home_brand_picks")
public class HomeBrandPick {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long brandId;
  private Integer sortOrder;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getBrandId() { return brandId; }
  public void setBrandId(Long brandId) { this.brandId = brandId; }
  public Integer getSortOrder() { return sortOrder; }
  public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
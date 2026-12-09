package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("home_product_picks")
public class HomeProductPick {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long productId;
  /** HOT / NEW / RECOMMEND */
  private String pickType;
  private Integer sortOrder;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public String getPickType() { return pickType; }
  public void setPickType(String pickType) { this.pickType = pickType; }
  public Integer getSortOrder() { return sortOrder; }
  public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
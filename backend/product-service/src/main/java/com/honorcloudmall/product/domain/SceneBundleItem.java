package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("scene_bundle_items")
public class SceneBundleItem {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long bundleId;
  private Long skuId;
  private Integer quantity;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getBundleId() { return bundleId; }
  public void setBundleId(Long bundleId) { this.bundleId = bundleId; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Integer getQuantity() { return quantity; }
  public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
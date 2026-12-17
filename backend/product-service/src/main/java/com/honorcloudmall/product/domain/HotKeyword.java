package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("hot_keywords")
public class HotKeyword {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String keyword;
  private Long shopId;
  private Integer sortOrder;
  private Integer status;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getKeyword() { return keyword; }
  public void setKeyword(String keyword) { this.keyword = keyword; }
  public Long getShopId() { return shopId; }
  public void setShopId(Long shopId) { this.shopId = shopId; }
  public Integer getSortOrder() { return sortOrder; }
  public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
  public Integer getStatus() { return status; }
  public void setStatus(Integer status) { this.status = status; }
}
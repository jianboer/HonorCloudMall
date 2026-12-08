package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("banners")
public class Banner {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long shopId;
  private String title;
  private String imageUrl;
  private String linkUrl;
  private Integer sortOrder;
  private Integer status;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getShopId() { return shopId; }
  public void setShopId(Long shopId) { this.shopId = shopId; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getImageUrl() { return imageUrl; }
  public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
  public String getLinkUrl() { return linkUrl; }
  public void setLinkUrl(String linkUrl) { this.linkUrl = linkUrl; }
  public Integer getSortOrder() { return sortOrder; }
  public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
  public Integer getStatus() { return status; }
  public void setStatus(Integer status) { this.status = status; }
}
package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("nav_entries")
public class NavEntry {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String title;
  private String icon;
  private String linkPath;
  private Integer sortOrder;
  private Integer status;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getIcon() { return icon; }
  public void setIcon(String icon) { this.icon = icon; }
  public String getLinkPath() { return linkPath; }
  public void setLinkPath(String linkPath) { this.linkPath = linkPath; }
  public Integer getSortOrder() { return sortOrder; }
  public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
  public Integer getStatus() { return status; }
  public void setStatus(Integer status) { this.status = status; }
}
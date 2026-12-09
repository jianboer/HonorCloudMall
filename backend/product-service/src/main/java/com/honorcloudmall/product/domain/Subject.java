package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("subjects")
public class Subject {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String title;
  private String subtitle;
  private String coverUrl;
  private String categoryLabel;
  private Integer sortOrder;
  private Integer status;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getSubtitle() { return subtitle; }
  public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
  public String getCoverUrl() { return coverUrl; }
  public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
  public String getCategoryLabel() { return categoryLabel; }
  public void setCategoryLabel(String categoryLabel) { this.categoryLabel = categoryLabel; }
  public Integer getSortOrder() { return sortOrder; }
  public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
  public Integer getStatus() { return status; }
  public void setStatus(Integer status) { this.status = status; }
}
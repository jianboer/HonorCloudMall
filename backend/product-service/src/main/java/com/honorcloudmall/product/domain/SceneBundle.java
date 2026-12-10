package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

@TableName("scene_bundles")
public class SceneBundle {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String code;
  private String title;
  private String subtitle;
  private String coverUrl;
  private BigDecimal bundlePrice;
  private Integer status;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getCode() { return code; }
  public void setCode(String code) { this.code = code; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getSubtitle() { return subtitle; }
  public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
  public String getCoverUrl() { return coverUrl; }
  public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
  public BigDecimal getBundlePrice() { return bundlePrice; }
  public void setBundlePrice(BigDecimal bundlePrice) { this.bundlePrice = bundlePrice; }
  public Integer getStatus() { return status; }
  public void setStatus(Integer status) { this.status = status; }
}
package com.honorcloudmall.promotion.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("group_buy_activities")
public class GroupBuyActivity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long productId;
  private Long skuId;
  private String title;
  private BigDecimal groupPrice;
  private BigDecimal originalPrice;
  private Integer requiredMembers;
  private Integer hoursToExpire;
  private LocalDateTime startTime;
  private LocalDateTime endTime;
  private Integer status;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public BigDecimal getGroupPrice() { return groupPrice; }
  public void setGroupPrice(BigDecimal groupPrice) { this.groupPrice = groupPrice; }
  public BigDecimal getOriginalPrice() { return originalPrice; }
  public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
  public Integer getRequiredMembers() { return requiredMembers; }
  public void setRequiredMembers(Integer requiredMembers) { this.requiredMembers = requiredMembers; }
  public Integer getHoursToExpire() { return hoursToExpire; }
  public void setHoursToExpire(Integer hoursToExpire) { this.hoursToExpire = hoursToExpire; }
  public LocalDateTime getStartTime() { return startTime; }
  public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
  public LocalDateTime getEndTime() { return endTime; }
  public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
  public Integer getStatus() { return status; }
  public void setStatus(Integer status) { this.status = status; }
}
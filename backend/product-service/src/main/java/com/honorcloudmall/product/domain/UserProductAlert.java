package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("user_product_alerts")
public class UserProductAlert {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long userId;
  private Long productId;
  private String alertType;
  private BigDecimal baselinePrice;
  private BigDecimal targetPrice;
  private Integer notified;
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public String getAlertType() { return alertType; }
  public void setAlertType(String alertType) { this.alertType = alertType; }
  public BigDecimal getBaselinePrice() { return baselinePrice; }
  public void setBaselinePrice(BigDecimal baselinePrice) { this.baselinePrice = baselinePrice; }
  public BigDecimal getTargetPrice() { return targetPrice; }
  public void setTargetPrice(BigDecimal targetPrice) { this.targetPrice = targetPrice; }
  public Integer getNotified() { return notified; }
  public void setNotified(Integer notified) { this.notified = notified; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
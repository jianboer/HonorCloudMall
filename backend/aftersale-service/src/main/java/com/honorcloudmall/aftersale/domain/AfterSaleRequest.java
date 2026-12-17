package com.honorcloudmall.aftersale.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("after_sale_requests")
public class AfterSaleRequest {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String orderNo;
  private Long userId;
  private String reason;
  private String status;
  private BigDecimal refundAmount;
  private String refundType;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getOrderNo() { return orderNo; }
  public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getReason() { return reason; }
  public void setReason(String reason) { this.reason = reason; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public BigDecimal getRefundAmount() { return refundAmount; }
  public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
  public String getRefundType() { return refundType; }
  public void setRefundType(String refundType) { this.refundType = refundType; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
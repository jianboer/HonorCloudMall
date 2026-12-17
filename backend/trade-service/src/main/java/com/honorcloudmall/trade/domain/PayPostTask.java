package com.honorcloudmall.trade.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("pay_post_tasks")
public class PayPostTask {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long orderId;
  private String taskType;
  private Long skuId;
  private Integer quantity;
  private Long userId;
  private Integer pointsDelta;
  private String refNo;
  private String status;
  private Integer retryCount;
  private String lastError;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getOrderId() { return orderId; }
  public void setOrderId(Long orderId) { this.orderId = orderId; }
  public String getTaskType() { return taskType; }
  public void setTaskType(String taskType) { this.taskType = taskType; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Integer getQuantity() { return quantity; }
  public void setQuantity(Integer quantity) { this.quantity = quantity; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public Integer getPointsDelta() { return pointsDelta; }
  public void setPointsDelta(Integer pointsDelta) { this.pointsDelta = pointsDelta; }
  public String getRefNo() { return refNo; }
  public void setRefNo(String refNo) { this.refNo = refNo; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public Integer getRetryCount() { return retryCount; }
  public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }
  public String getLastError() { return lastError; }
  public void setLastError(String lastError) { this.lastError = lastError; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
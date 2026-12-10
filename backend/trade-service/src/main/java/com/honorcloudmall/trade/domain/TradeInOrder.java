package com.honorcloudmall.trade.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("trade_in_orders")
public class TradeInOrder {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long userId;
  private Long quoteId;
  private Long orderId;
  private String orderNo;
  private Long recycleSkuId;
  private String status;
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public Long getQuoteId() { return quoteId; }
  public void setQuoteId(Long quoteId) { this.quoteId = quoteId; }
  public Long getOrderId() { return orderId; }
  public void setOrderId(Long orderId) { this.orderId = orderId; }
  public String getOrderNo() { return orderNo; }
  public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
  public Long getRecycleSkuId() { return recycleSkuId; }
  public void setRecycleSkuId(Long recycleSkuId) { this.recycleSkuId = recycleSkuId; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
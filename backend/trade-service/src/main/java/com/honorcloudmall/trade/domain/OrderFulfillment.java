package com.honorcloudmall.trade.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("order_fulfillments")
public class OrderFulfillment {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long orderId;
  private Long shopId;
  private String status;
  private String shippingCompany;
  private String trackingNo;
  private LocalDateTime shippedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getOrderId() { return orderId; }
  public void setOrderId(Long orderId) { this.orderId = orderId; }
  public Long getShopId() { return shopId; }
  public void setShopId(Long shopId) { this.shopId = shopId; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getShippingCompany() { return shippingCompany; }
  public void setShippingCompany(String shippingCompany) { this.shippingCompany = shippingCompany; }
  public String getTrackingNo() { return trackingNo; }
  public void setTrackingNo(String trackingNo) { this.trackingNo = trackingNo; }
  public LocalDateTime getShippedAt() { return shippedAt; }
  public void setShippedAt(LocalDateTime shippedAt) { this.shippedAt = shippedAt; }
}
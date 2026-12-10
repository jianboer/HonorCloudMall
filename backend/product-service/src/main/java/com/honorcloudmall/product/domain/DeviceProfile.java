package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("device_profiles")
public class DeviceProfile {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long userId;
  private Long orderId;
  private String orderNo;
  private Long productId;
  private Long skuId;
  private String deviceName;
  private String serialNo;
  private String imei;
  private LocalDateTime boundAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public Long getOrderId() { return orderId; }
  public void setOrderId(Long orderId) { this.orderId = orderId; }
  public String getOrderNo() { return orderNo; }
  public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public String getDeviceName() { return deviceName; }
  public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
  public String getSerialNo() { return serialNo; }
  public void setSerialNo(String serialNo) { this.serialNo = serialNo; }
  public String getImei() { return imei; }
  public void setImei(String imei) { this.imei = imei; }
  public LocalDateTime getBoundAt() { return boundAt; }
  public void setBoundAt(LocalDateTime boundAt) { this.boundAt = boundAt; }
}
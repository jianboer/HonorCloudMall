package com.honorcloudmall.trade.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("orders")
public class Order {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String orderNo;
  private Long userId;
  private BigDecimal totalAmount;
  private BigDecimal discountAmount;
  private BigDecimal payAmount;
  private String couponCode;
  private String status;
  private String receiverName;
  private String receiverPhone;
  private String receiverAddress;
  private String remark;
  private String shippingCompany;
  private String trackingNo;
  private LocalDateTime createdAt;
  private LocalDateTime paidAt;
  private LocalDateTime shippedAt;
  private LocalDateTime completedAt;
  private BigDecimal shippingFee;
  private Integer pointsUsed;
  private LocalDateTime expireAt;
  private String invoiceTitle;
  private String invoiceTaxNo;
  private Long tradeInQuoteId;
  private BigDecimal tradeInDeduct;
  private Integer giftMode;
  private String giftMessage;
  private Integer hidePriceOnReceipt;
  private String deliveryPreference;
  private Integer lateCompensation;
  private BigDecimal flexDeliveryDiscount;
  private LocalDate preferredDeliveryDate;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getOrderNo() { return orderNo; }
  public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public BigDecimal getTotalAmount() { return totalAmount; }
  public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
  public BigDecimal getDiscountAmount() { return discountAmount; }
  public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
  public BigDecimal getPayAmount() { return payAmount; }
  public void setPayAmount(BigDecimal payAmount) { this.payAmount = payAmount; }
  public String getCouponCode() { return couponCode; }
  public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getReceiverName() { return receiverName; }
  public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
  public String getReceiverPhone() { return receiverPhone; }
  public void setReceiverPhone(String receiverPhone) { this.receiverPhone = receiverPhone; }
  public String getReceiverAddress() { return receiverAddress; }
  public void setReceiverAddress(String receiverAddress) { this.receiverAddress = receiverAddress; }
  public String getRemark() { return remark; }
  public void setRemark(String remark) { this.remark = remark; }
  public String getShippingCompany() { return shippingCompany; }
  public void setShippingCompany(String shippingCompany) { this.shippingCompany = shippingCompany; }
  public String getTrackingNo() { return trackingNo; }
  public void setTrackingNo(String trackingNo) { this.trackingNo = trackingNo; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getPaidAt() { return paidAt; }
  public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
  public LocalDateTime getShippedAt() { return shippedAt; }
  public void setShippedAt(LocalDateTime shippedAt) { this.shippedAt = shippedAt; }
  public LocalDateTime getCompletedAt() { return completedAt; }
  public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
  public BigDecimal getShippingFee() { return shippingFee; }
  public void setShippingFee(BigDecimal shippingFee) { this.shippingFee = shippingFee; }
  public Integer getPointsUsed() { return pointsUsed; }
  public void setPointsUsed(Integer pointsUsed) { this.pointsUsed = pointsUsed; }
  public LocalDateTime getExpireAt() { return expireAt; }
  public void setExpireAt(LocalDateTime expireAt) { this.expireAt = expireAt; }
  public String getInvoiceTitle() { return invoiceTitle; }
  public void setInvoiceTitle(String invoiceTitle) { this.invoiceTitle = invoiceTitle; }
  public String getInvoiceTaxNo() { return invoiceTaxNo; }
  public void setInvoiceTaxNo(String invoiceTaxNo) { this.invoiceTaxNo = invoiceTaxNo; }
  public Long getTradeInQuoteId() { return tradeInQuoteId; }
  public void setTradeInQuoteId(Long tradeInQuoteId) { this.tradeInQuoteId = tradeInQuoteId; }
  public BigDecimal getTradeInDeduct() { return tradeInDeduct; }
  public void setTradeInDeduct(BigDecimal tradeInDeduct) { this.tradeInDeduct = tradeInDeduct; }
  public Integer getGiftMode() { return giftMode; }
  public void setGiftMode(Integer giftMode) { this.giftMode = giftMode; }
  public String getGiftMessage() { return giftMessage; }
  public void setGiftMessage(String giftMessage) { this.giftMessage = giftMessage; }
  public Integer getHidePriceOnReceipt() { return hidePriceOnReceipt; }
  public void setHidePriceOnReceipt(Integer hidePriceOnReceipt) { this.hidePriceOnReceipt = hidePriceOnReceipt; }
  public String getDeliveryPreference() { return deliveryPreference; }
  public void setDeliveryPreference(String deliveryPreference) { this.deliveryPreference = deliveryPreference; }
  public Integer getLateCompensation() { return lateCompensation; }
  public void setLateCompensation(Integer lateCompensation) { this.lateCompensation = lateCompensation; }
  public BigDecimal getFlexDeliveryDiscount() { return flexDeliveryDiscount; }
  public void setFlexDeliveryDiscount(BigDecimal flexDeliveryDiscount) { this.flexDeliveryDiscount = flexDeliveryDiscount; }
  public LocalDate getPreferredDeliveryDate() { return preferredDeliveryDate; }
  public void setPreferredDeliveryDate(LocalDate preferredDeliveryDate) { this.preferredDeliveryDate = preferredDeliveryDate; }
}
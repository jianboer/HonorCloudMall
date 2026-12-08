package com.honorcloudmall.trade.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("invoice_records")
public class InvoiceRecord {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long orderId;
  private String orderNo;
  private Long userId;
  private String title;
  private String taxNo;
  private BigDecimal amount;
  private String invoiceType;
  private String status;
  private LocalDateTime issuedAt;
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getOrderId() { return orderId; }
  public void setOrderId(Long orderId) { this.orderId = orderId; }
  public String getOrderNo() { return orderNo; }
  public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getTaxNo() { return taxNo; }
  public void setTaxNo(String taxNo) { this.taxNo = taxNo; }
  public BigDecimal getAmount() { return amount; }
  public void setAmount(BigDecimal amount) { this.amount = amount; }
  public String getInvoiceType() { return invoiceType; }
  public void setInvoiceType(String invoiceType) { this.invoiceType = invoiceType; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public LocalDateTime getIssuedAt() { return issuedAt; }
  public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
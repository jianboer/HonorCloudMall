package com.honorcloudmall.trade.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("trade_in_quotes")
public class TradeInQuote {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long userId;
  private String deviceModel;
  private String conditionGrade;
  private Integer hasDamage;
  private BigDecimal quoteAmount;
  private String status;
  private LocalDateTime expireAt;
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getDeviceModel() { return deviceModel; }
  public void setDeviceModel(String deviceModel) { this.deviceModel = deviceModel; }
  public String getConditionGrade() { return conditionGrade; }
  public void setConditionGrade(String conditionGrade) { this.conditionGrade = conditionGrade; }
  public Integer getHasDamage() { return hasDamage; }
  public void setHasDamage(Integer hasDamage) { this.hasDamage = hasDamage; }
  public BigDecimal getQuoteAmount() { return quoteAmount; }
  public void setQuoteAmount(BigDecimal quoteAmount) { this.quoteAmount = quoteAmount; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public LocalDateTime getExpireAt() { return expireAt; }
  public void setExpireAt(LocalDateTime expireAt) { this.expireAt = expireAt; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
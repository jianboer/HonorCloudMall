package com.honorcloudmall.identity.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("member_points")
public class MemberPoints {
  @TableId
  private Long userId;
  private Integer balance;
  private String tier;
  private java.math.BigDecimal earnRate;
  private Integer tierLocked;
  private LocalDateTime updatedAt;

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public Integer getBalance() { return balance; }
  public void setBalance(Integer balance) { this.balance = balance; }
  public String getTier() { return tier; }
  public void setTier(String tier) { this.tier = tier; }
  public java.math.BigDecimal getEarnRate() { return earnRate; }
  public void setEarnRate(java.math.BigDecimal earnRate) { this.earnRate = earnRate; }
  public Integer getTierLocked() { return tierLocked; }
  public void setTierLocked(Integer tierLocked) { this.tierLocked = tierLocked; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
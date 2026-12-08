package com.honorcloudmall.promotion.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("coupon_user_claims")
public class CouponUserClaim {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long userId;
  private String couponCode;
  private LocalDateTime claimedAt;
  private String usedOrderNo;
  private LocalDateTime usedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getCouponCode() { return couponCode; }
  public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
  public LocalDateTime getClaimedAt() { return claimedAt; }
  public void setClaimedAt(LocalDateTime claimedAt) { this.claimedAt = claimedAt; }
  public String getUsedOrderNo() { return usedOrderNo; }
  public void setUsedOrderNo(String usedOrderNo) { this.usedOrderNo = usedOrderNo; }
  public LocalDateTime getUsedAt() { return usedAt; }
  public void setUsedAt(LocalDateTime usedAt) { this.usedAt = usedAt; }
}
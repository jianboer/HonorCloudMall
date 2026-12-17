package com.honorcloudmall.identity.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("points_ledger")
public class PointsLedger {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long userId;
  private Integer delta;
  private String reason;
  private String refNo;
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public Integer getDelta() { return delta; }
  public void setDelta(Integer delta) { this.delta = delta; }
  public String getReason() { return reason; }
  public void setReason(String reason) { this.reason = reason; }
  public String getRefNo() { return refNo; }
  public void setRefNo(String refNo) { this.refNo = refNo; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
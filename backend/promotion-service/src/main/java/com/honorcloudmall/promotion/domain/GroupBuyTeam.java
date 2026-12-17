package com.honorcloudmall.promotion.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("group_buy_teams")
public class GroupBuyTeam {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long activityId;
  private String shareCode;
  private Long leaderUserId;
  private Integer memberCount;
  private String status;
  private LocalDateTime expireAt;
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getActivityId() { return activityId; }
  public void setActivityId(Long activityId) { this.activityId = activityId; }
  public String getShareCode() { return shareCode; }
  public void setShareCode(String shareCode) { this.shareCode = shareCode; }
  public Long getLeaderUserId() { return leaderUserId; }
  public void setLeaderUserId(Long leaderUserId) { this.leaderUserId = leaderUserId; }
  public Integer getMemberCount() { return memberCount; }
  public void setMemberCount(Integer memberCount) { this.memberCount = memberCount; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public LocalDateTime getExpireAt() { return expireAt; }
  public void setExpireAt(LocalDateTime expireAt) { this.expireAt = expireAt; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
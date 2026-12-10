package com.honorcloudmall.search.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("merchant_agent_profiles")
public class MerchantAgentProfile {
  @TableId
  private Long userId;
  private String agentName;
  private String focusSummary;
  private LocalDateTime updatedAt;

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getAgentName() { return agentName; }
  public void setAgentName(String agentName) { this.agentName = agentName; }
  public String getFocusSummary() { return focusSummary; }
  public void setFocusSummary(String focusSummary) { this.focusSummary = focusSummary; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
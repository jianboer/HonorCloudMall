package com.honorcloudmall.search.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("merchant_agent_skills")
public class MerchantAgentSkill {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long userId;
  private String skillCode;
  private String title;
  private String configJson;
  private Integer enabled;
  private Integer sortOrder;
  private LocalDateTime updatedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getSkillCode() { return skillCode; }
  public void setSkillCode(String skillCode) { this.skillCode = skillCode; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getConfigJson() { return configJson; }
  public void setConfigJson(String configJson) { this.configJson = configJson; }
  public Integer getEnabled() { return enabled; }
  public void setEnabled(Integer enabled) { this.enabled = enabled; }
  public Integer getSortOrder() { return sortOrder; }
  public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
package com.honorcloudmall.identity.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("user_growth")
public class UserGrowth {
  @TableId
  private Long userId;
  private Integer level;
  private Integer growthValue;
  private LocalDateTime updatedAt;

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public Integer getLevel() { return level; }
  public void setLevel(Integer level) { this.level = level; }
  public Integer getGrowthValue() { return growthValue; }
  public void setGrowthValue(Integer growthValue) { this.growthValue = growthValue; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
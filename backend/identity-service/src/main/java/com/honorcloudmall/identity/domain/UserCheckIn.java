package com.honorcloudmall.identity.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

@TableName("user_check_ins")
public class UserCheckIn {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long userId;
  private LocalDate checkDate;
  private Integer growthReward;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public LocalDate getCheckDate() { return checkDate; }
  public void setCheckDate(LocalDate checkDate) { this.checkDate = checkDate; }
  public Integer getGrowthReward() { return growthReward; }
  public void setGrowthReward(Integer growthReward) { this.growthReward = growthReward; }
}
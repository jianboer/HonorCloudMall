package com.honorcloudmall.identity.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("growth_tasks")
public class GrowthTask {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String taskCode;
  private String title;
  private String description;
  private Integer growthReward;
  private Integer pointsReward;
  private Integer daily;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getTaskCode() { return taskCode; }
  public void setTaskCode(String taskCode) { this.taskCode = taskCode; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }
  public Integer getGrowthReward() { return growthReward; }
  public void setGrowthReward(Integer growthReward) { this.growthReward = growthReward; }
  public Integer getPointsReward() { return pointsReward; }
  public void setPointsReward(Integer pointsReward) { this.pointsReward = pointsReward; }
  public Integer getDaily() { return daily; }
  public void setDaily(Integer daily) { this.daily = daily; }
}
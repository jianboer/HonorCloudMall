package com.honorcloudmall.identity.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

@TableName("user_task_progress")
public class UserTaskProgress {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long userId;
  private Long taskId;
  private LocalDate progressDate;
  private Integer completed;
  private Integer claimed;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public Long getTaskId() { return taskId; }
  public void setTaskId(Long taskId) { this.taskId = taskId; }
  public LocalDate getProgressDate() { return progressDate; }
  public void setProgressDate(LocalDate progressDate) { this.progressDate = progressDate; }
  public Integer getCompleted() { return completed; }
  public void setCompleted(Integer completed) { this.completed = completed; }
  public Integer getClaimed() { return claimed; }
  public void setClaimed(Integer claimed) { this.claimed = claimed; }
}
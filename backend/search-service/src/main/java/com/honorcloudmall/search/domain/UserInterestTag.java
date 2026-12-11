package com.honorcloudmall.search.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("user_interest_tags")
public class UserInterestTag {
  private Long userId;
  private String tag;
  private String tagType;
  private Double score;
  private LocalDateTime updatedAt;

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getTag() { return tag; }
  public void setTag(String tag) { this.tag = tag; }
  public String getTagType() { return tagType; }
  public void setTagType(String tagType) { this.tagType = tagType; }
  public Double getScore() { return score; }
  public void setScore(Double score) { this.score = score; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

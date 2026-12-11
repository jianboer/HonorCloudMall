package com.honorcloudmall.search.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("interest_tag_relations")
public class InterestTagRelation {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String sourceTag;
  private String relatedTag;
  private Double strength;
  private String relationType;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getSourceTag() { return sourceTag; }
  public void setSourceTag(String sourceTag) { this.sourceTag = sourceTag; }
  public String getRelatedTag() { return relatedTag; }
  public void setRelatedTag(String relatedTag) { this.relatedTag = relatedTag; }
  public Double getStrength() { return strength; }
  public void setStrength(Double strength) { this.strength = strength; }
  public String getRelationType() { return relationType; }
  public void setRelationType(String relationType) { this.relationType = relationType; }
}

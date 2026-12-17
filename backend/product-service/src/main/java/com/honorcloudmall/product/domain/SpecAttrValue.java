package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("spec_attr_values")
public class SpecAttrValue {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long attrId;
  private String value;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getAttrId() { return attrId; }
  public void setAttrId(Long attrId) { this.attrId = attrId; }
  public String getValue() { return value; }
  public void setValue(String value) { this.value = value; }
}
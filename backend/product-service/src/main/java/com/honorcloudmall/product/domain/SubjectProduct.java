package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("subject_products")
public class SubjectProduct {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long subjectId;
  private Long productId;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getSubjectId() { return subjectId; }
  public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
}
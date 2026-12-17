package com.honorcloudmall.promotion.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

@TableName("full_reduction_rules")
public class FullReductionRule {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String title;
  private BigDecimal minAmount;
  private BigDecimal reductionAmount;
  private Integer status;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public BigDecimal getMinAmount() { return minAmount; }
  public void setMinAmount(BigDecimal minAmount) { this.minAmount = minAmount; }
  public BigDecimal getReductionAmount() { return reductionAmount; }
  public void setReductionAmount(BigDecimal reductionAmount) { this.reductionAmount = reductionAmount; }
  public Integer getStatus() { return status; }
  public void setStatus(Integer status) { this.status = status; }
}
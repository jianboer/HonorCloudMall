package com.honorcloudmall.promotion.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("seckill_activities")
public class SeckillActivity {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long skuId;
  private String title;
  private BigDecimal seckillPrice;
  private Integer stockLimit;
  private Integer soldCount;
  private LocalDateTime startTime;
  private LocalDateTime endTime;
  private Integer status;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public BigDecimal getSeckillPrice() { return seckillPrice; }
  public void setSeckillPrice(BigDecimal seckillPrice) { this.seckillPrice = seckillPrice; }
  public Integer getStockLimit() { return stockLimit; }
  public void setStockLimit(Integer stockLimit) { this.stockLimit = stockLimit; }
  public Integer getSoldCount() { return soldCount; }
  public void setSoldCount(Integer soldCount) { this.soldCount = soldCount; }
  public LocalDateTime getStartTime() { return startTime; }
  public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
  public LocalDateTime getEndTime() { return endTime; }
  public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
  public Integer getStatus() { return status; }
  public void setStatus(Integer status) { this.status = status; }
}
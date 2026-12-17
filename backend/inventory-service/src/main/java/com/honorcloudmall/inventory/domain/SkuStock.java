package com.honorcloudmall.inventory.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import java.time.LocalDateTime;

@TableName("sku_stock")
public class SkuStock {
  @TableId
  private Long skuId;
  private Integer available;
  private Integer locked;
  @Version
  private Integer version;
  private LocalDateTime updatedAt;

  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Integer getAvailable() { return available; }
  public void setAvailable(Integer available) { this.available = available; }
  public Integer getLocked() { return locked; }
  public void setLocked(Integer locked) { this.locked = locked; }
  public Integer getVersion() { return version; }
  public void setVersion(Integer version) { this.version = version; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
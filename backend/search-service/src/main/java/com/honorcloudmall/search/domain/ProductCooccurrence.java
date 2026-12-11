package com.honorcloudmall.search.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("product_cooccurrence")
public class ProductCooccurrence {
  private Long productIdA;
  private Long productIdB;
  private Integer hitCount;
  private LocalDateTime updatedAt;

  public Long getProductIdA() { return productIdA; }
  public void setProductIdA(Long productIdA) { this.productIdA = productIdA; }
  public Long getProductIdB() { return productIdB; }
  public void setProductIdB(Long productIdB) { this.productIdB = productIdB; }
  public Integer getHitCount() { return hitCount; }
  public void setHitCount(Integer hitCount) { this.hitCount = hitCount; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

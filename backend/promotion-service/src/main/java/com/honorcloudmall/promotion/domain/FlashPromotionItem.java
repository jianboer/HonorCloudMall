package com.honorcloudmall.promotion.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

@TableName("flash_promotion_items")
public class FlashPromotionItem {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long promotionId;
  private Long skuId;
  private Long productId;
  private BigDecimal flashPrice;
  private Integer stockLimit;
  private Integer soldCount;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getPromotionId() { return promotionId; }
  public void setPromotionId(Long promotionId) { this.promotionId = promotionId; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public BigDecimal getFlashPrice() { return flashPrice; }
  public void setFlashPrice(BigDecimal flashPrice) { this.flashPrice = flashPrice; }
  public Integer getStockLimit() { return stockLimit; }
  public void setStockLimit(Integer stockLimit) { this.stockLimit = stockLimit; }
  public Integer getSoldCount() { return soldCount; }
  public void setSoldCount(Integer soldCount) { this.soldCount = soldCount; }
}
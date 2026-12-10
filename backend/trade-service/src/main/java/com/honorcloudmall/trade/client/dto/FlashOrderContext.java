package com.honorcloudmall.trade.client.dto;

import java.math.BigDecimal;

public class FlashOrderContext {
  private Long flashItemId;
  private Long promotionId;
  private Long skuId;
  private Long productId;
  private String title;
  private BigDecimal flashPrice;

  public Long getFlashItemId() { return flashItemId; }
  public void setFlashItemId(Long flashItemId) { this.flashItemId = flashItemId; }
  public Long getPromotionId() { return promotionId; }
  public void setPromotionId(Long promotionId) { this.promotionId = promotionId; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public BigDecimal getFlashPrice() { return flashPrice; }
  public void setFlashPrice(BigDecimal flashPrice) { this.flashPrice = flashPrice; }
}
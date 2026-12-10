package com.honorcloudmall.search.client.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AgentFlashItemWire {
  private Long itemId;
  private Long promotionId;
  private String promotionTitle;
  private Long skuId;
  private Long productId;
  private BigDecimal flashPrice;
  private Integer stockLeft;
  private LocalDateTime endTime;

  public Long getItemId() { return itemId; }
  public void setItemId(Long itemId) { this.itemId = itemId; }
  public Long getPromotionId() { return promotionId; }
  public void setPromotionId(Long promotionId) { this.promotionId = promotionId; }
  public String getPromotionTitle() { return promotionTitle; }
  public void setPromotionTitle(String promotionTitle) { this.promotionTitle = promotionTitle; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public BigDecimal getFlashPrice() { return flashPrice; }
  public void setFlashPrice(BigDecimal flashPrice) { this.flashPrice = flashPrice; }
  public Integer getStockLeft() { return stockLeft; }
  public void setStockLeft(Integer stockLeft) { this.stockLeft = stockLeft; }
  public LocalDateTime getEndTime() { return endTime; }
  public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
}
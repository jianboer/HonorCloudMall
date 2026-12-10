package com.honorcloudmall.search.client.dto;

public class AgentReviewWire {
  private Long id;
  private Long productId;
  private String content;
  private Integer rating;
  private String merchantReply;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public String getContent() { return content; }
  public void setContent(String content) { this.content = content; }
  public Integer getRating() { return rating; }
  public void setRating(Integer rating) { this.rating = rating; }
  public String getMerchantReply() { return merchantReply; }
  public void setMerchantReply(String merchantReply) { this.merchantReply = merchantReply; }
}
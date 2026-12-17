package com.honorcloudmall.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("product_reviews")
public class ProductReview {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long productId;
  private Long userId;
  private String username;
  private Integer rating;
  private String content;
  private LocalDateTime createdAt;
  private String imageUrls;
  private String merchantReply;
  private LocalDateTime repliedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }
  public String getUsername() { return username; }
  public void setUsername(String username) { this.username = username; }
  public Integer getRating() { return rating; }
  public void setRating(Integer rating) { this.rating = rating; }
  public String getContent() { return content; }
  public void setContent(String content) { this.content = content; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public String getImageUrls() { return imageUrls; }
  public void setImageUrls(String imageUrls) { this.imageUrls = imageUrls; }
  public String getMerchantReply() { return merchantReply; }
  public void setMerchantReply(String merchantReply) { this.merchantReply = merchantReply; }
  public LocalDateTime getRepliedAt() { return repliedAt; }
  public void setRepliedAt(LocalDateTime repliedAt) { this.repliedAt = repliedAt; }
}
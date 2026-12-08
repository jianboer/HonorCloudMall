package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.product.domain.ProductReview;
import com.honorcloudmall.product.dto.ReviewCreateRequest;
import com.honorcloudmall.product.mapper.ProductReviewMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {
  private final ProductReviewMapper reviewMapper;

  public ReviewService(ProductReviewMapper reviewMapper) {
    this.reviewMapper = reviewMapper;
  }

  public List<ProductReview> listByProduct(Long productId) {
    return reviewMapper.selectList(new LambdaQueryWrapper<ProductReview>()
        .eq(ProductReview::getProductId, productId).orderByDesc(ProductReview::getId));
  }

  public Long create(Long productId, Long userId, String username, ReviewCreateRequest request) {
    ProductReview review = new ProductReview();
    review.setProductId(productId);
    review.setUserId(userId);
    review.setUsername(username != null ? username : "buyer");
    review.setRating(request.rating());
    review.setContent(request.content());
    review.setImageUrls(request.imageUrls());
    reviewMapper.insert(review);
    return review.getId();
  }

  public void merchantReply(Long reviewId, Long shopId, String reply) {
    ProductReview review = reviewMapper.selectById(reviewId);
    if (review == null) {
      return;
    }
    review.setMerchantReply(reply);
    review.setRepliedAt(java.time.LocalDateTime.now());
    reviewMapper.updateById(review);
  }

  public List<ProductReview> listForMerchant(Long shopId) {
    return reviewMapper.selectList(new LambdaQueryWrapper<ProductReview>()
        .orderByDesc(ProductReview::getId).last("LIMIT 100"));
  }
}
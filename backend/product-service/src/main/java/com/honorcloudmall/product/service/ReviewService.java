package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.ProductReview;
import com.honorcloudmall.product.dto.ReviewCreateRequest;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.ProductReviewMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {
  private final ProductReviewMapper reviewMapper;
  private final ProductMapper productMapper;

  public ReviewService(ProductReviewMapper reviewMapper, ProductMapper productMapper) {
    this.reviewMapper = reviewMapper;
    this.productMapper = productMapper;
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
      throw new BusinessException(ErrorCodes.NOT_FOUND, "评价不存在");
    }
    Product product = productMapper.selectById(review.getProductId());
    if (product == null || !shopId.equals(product.getShopId())) {
      throw new BusinessException(ErrorCodes.FORBIDDEN, "无权回复该评价");
    }
    review.setMerchantReply(reply);
    review.setRepliedAt(java.time.LocalDateTime.now());
    reviewMapper.updateById(review);
  }

  public List<ProductReview> listForMerchant(Long shopId) {
    List<Long> productIds = productMapper.selectList(new LambdaQueryWrapper<Product>()
            .eq(Product::getShopId, shopId).select(Product::getId))
        .stream().map(Product::getId).toList();
    if (productIds.isEmpty()) {
      return List.of();
    }
    return reviewMapper.selectList(new LambdaQueryWrapper<ProductReview>()
        .in(ProductReview::getProductId, productIds)
        .orderByDesc(ProductReview::getId).last("LIMIT 100"));
  }
}
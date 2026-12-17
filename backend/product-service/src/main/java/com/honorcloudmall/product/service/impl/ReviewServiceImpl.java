package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.client.TradePurchaseClient;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.ProductReview;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.dto.ReviewCreateRequest;
import com.honorcloudmall.product.mapper.ProductMapper;
import com.honorcloudmall.product.mapper.ProductReviewMapper;
import com.honorcloudmall.product.mapper.SkuMapper;
import com.honorcloudmall.product.service.ReviewService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ReviewServiceImpl implements ReviewService {
  private final ProductReviewMapper reviewMapper;
  private final ProductMapper productMapper;
  private final SkuMapper skuMapper;
  private final TradePurchaseClient tradePurchaseClient;

  public ReviewServiceImpl(
      ProductReviewMapper reviewMapper,
      ProductMapper productMapper,
      SkuMapper skuMapper,
      TradePurchaseClient tradePurchaseClient) {
    this.reviewMapper = reviewMapper;
    this.productMapper = productMapper;
    this.skuMapper = skuMapper;
    this.tradePurchaseClient = tradePurchaseClient;
  }

  @Override
  public List<ProductReview> listByProduct(Long productId) {
    return reviewMapper.selectByProductIdOrdered(productId);
  }

  @Override
  public Long create(Long productId, Long userId, String username, ReviewCreateRequest request) {
    long reviewed = reviewMapper.countByProductAndUser(productId, userId);
    if (reviewed > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "您已评价过该商品");
    }
    List<Long> skuIds = skuMapper.selectByProductId(productId).stream().map(Sku::getId).toList();
    if (skuIds.isEmpty()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "商品规格不存在");
    }
    Map<String, Object> body = new HashMap<>();
    body.put("userId", userId);
    body.put("skuIds", skuIds);
    ApiResponse<Boolean> purchased = tradePurchaseClient.purchasedCheck(body);
    if (purchased == null || purchased.code() != 0 || !Boolean.TRUE.equals(purchased.data())) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "仅购买并完成支付的用户可评价");
    }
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

  @Override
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

  @Override
  public List<ProductReview> listForMerchant(Long shopId) {
    List<Long> productIds = productMapper.selectIdListByShopId(shopId);
    if (productIds.isEmpty()) {
      return List.of();
    }
    return reviewMapper.selectByProductIdsLimited(productIds, 100);
  }
}
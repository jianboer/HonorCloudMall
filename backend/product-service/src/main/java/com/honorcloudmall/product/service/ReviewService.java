package com.honorcloudmall.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

public interface ReviewService {
  public List<ProductReview> listByProduct(Long productId);
  public Long create(Long productId, Long userId, String username, ReviewCreateRequest request);
  public void merchantReply(Long reviewId, Long shopId, String reply);
  public List<ProductReview> listForMerchant(Long shopId);
}

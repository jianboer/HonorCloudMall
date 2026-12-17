package com.honorcloudmall.product.service;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.ProductReview;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.dto.ReviewCreateRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

public interface ReviewService {
  List<ProductReview> listByProduct(Long productId);

  Long create(Long productId, Long userId, String username, ReviewCreateRequest request);

  void merchantReply(Long reviewId, Long shopId, String reply);

  List<ProductReview> listForMerchant(Long shopId);
}

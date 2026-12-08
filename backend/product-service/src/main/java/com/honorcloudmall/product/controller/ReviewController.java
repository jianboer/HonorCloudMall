package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.domain.ProductReview;
import com.honorcloudmall.product.dto.ReviewCreateRequest;
import com.honorcloudmall.product.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ReviewController {
  private final ReviewService reviewService;

  public ReviewController(ReviewService reviewService) {
    this.reviewService = reviewService;
  }

  @GetMapping("/{productId}/reviews")
  public ApiResponse<List<ProductReview>> list(@PathVariable Long productId) {
    return ApiResponse.ok(reviewService.listByProduct(productId));
  }

  @PostMapping("/{productId}/reviews")
  public ApiResponse<Long> create(
      @PathVariable Long productId,
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = "X-Username", defaultValue = "buyer") String username,
      @Valid @RequestBody ReviewCreateRequest request) {
    return ApiResponse.ok(reviewService.create(productId, userId, username, request));
  }
}
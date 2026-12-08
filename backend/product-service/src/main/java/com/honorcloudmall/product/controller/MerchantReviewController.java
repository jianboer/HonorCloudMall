package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.product.domain.ProductReview;
import com.honorcloudmall.product.service.ReviewService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/merchant/reviews")
@RequireRole({ServiceConstants.ROLE_MERCHANT, ServiceConstants.ROLE_ADMIN})
public class MerchantReviewController {
  private final ReviewService reviewService;

  public MerchantReviewController(ReviewService reviewService) {
    this.reviewService = reviewService;
  }

  @GetMapping
  public ApiResponse<List<ProductReview>> list(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(reviewService.listForMerchant(userId));
  }

  @PostMapping("/{reviewId}/reply")
  public ApiResponse<Void> reply(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long reviewId,
      @RequestBody Map<String, String> body) {
    reviewService.merchantReply(reviewId, userId, body.get("reply"));
    return ApiResponse.ok();
  }
}
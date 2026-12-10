package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.product.domain.ProductReview;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.service.MallCatalogService;
import com.honorcloudmall.product.service.ReviewService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/merchant/reviews")
@RequireRole({ServiceConstants.ROLE_MERCHANT, ServiceConstants.ROLE_ADMIN})
public class MerchantReviewController {
  private final ReviewService reviewService;
  private final MallCatalogService mallCatalogService;

  public MerchantReviewController(ReviewService reviewService, MallCatalogService mallCatalogService) {
    this.reviewService = reviewService;
    this.mallCatalogService = mallCatalogService;
  }

  @GetMapping
  public ApiResponse<List<ProductReview>> list(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId) {
    return ApiResponse.ok(reviewService.listForMerchant(requireShopId(userId, shopId)));
  }

  @PostMapping("/{reviewId}/reply")
  public ApiResponse<Void> reply(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId,
      @PathVariable Long reviewId,
      @RequestBody Map<String, String> body) {
    reviewService.merchantReply(reviewId, requireShopId(userId, shopId), body.get("reply"));
    return ApiResponse.ok();
  }

  private Long requireShopId(Long userId, Long shopId) {
    Shop shop = mallCatalogService.resolveOwnedShop(userId, shopId);
    if (shop == null || shop.getId() == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "尚未绑定店铺");
    }
    return shop.getId();
  }
}
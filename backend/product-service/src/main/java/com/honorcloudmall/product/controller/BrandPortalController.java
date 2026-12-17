package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.service.BrandFollowService;
import com.honorcloudmall.product.service.HomeContentService;
import com.honorcloudmall.product.service.MallCatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/brands")
public class BrandPortalController {
  private final HomeContentService homeContentService;
  private final MallCatalogService mallCatalogService;
  private final BrandFollowService brandFollowService;

  public BrandPortalController(
      HomeContentService homeContentService,
      MallCatalogService mallCatalogService,
      BrandFollowService brandFollowService) {
    this.homeContentService = homeContentService;
    this.mallCatalogService = mallCatalogService;
    this.brandFollowService = brandFollowService;
  }

  @GetMapping("/recommend")
  public ApiResponse<List<Brand>> recommend(
      @RequestParam(defaultValue = "6") int size) {
    return ApiResponse.ok(homeContentService.recommendBrands(size));
  }

  @GetMapping("/followed")
  public ApiResponse<List<Brand>> followed(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(brandFollowService.followedBrands(userId));
  }

  @GetMapping("/{id}")
  public ApiResponse<Brand> detail(@PathVariable Long id) {
    return ApiResponse.ok(homeContentService.getBrand(id));
  }

  @GetMapping("/{id}/products")
  public ApiResponse<PageResult<Product>> products(
      @PathVariable Long id,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "12") int size) {
    return ApiResponse.ok(mallCatalogService.searchProducts(page, size, null, null, id, null, null, null, "sales", true));
  }

  @PostMapping("/{id}/follow")
  public ApiResponse<Void> follow(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long id) {
    homeContentService.getBrand(id);
    brandFollowService.follow(userId, id);
    return ApiResponse.ok();
  }

  @DeleteMapping("/{id}/follow")
  public ApiResponse<Void> unfollow(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long id) {
    brandFollowService.unfollow(userId, id);
    return ApiResponse.ok();
  }
}
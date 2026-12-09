package com.honorcloudmall.search.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.service.ProductSearchService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search/internal")
public class SearchInternalController {
  private final ProductSearchService productSearchService;

  public SearchInternalController(ProductSearchService productSearchService) {
    this.productSearchService = productSearchService;
  }

  @PostMapping("/products/{productId}/sync")
  public ApiResponse<Void> sync(@PathVariable Long productId) {
    productSearchService.syncProductById(productId);
    return ApiResponse.ok();
  }

  @DeleteMapping("/products/{productId}")
  public ApiResponse<Void> remove(@PathVariable Long productId) {
    productSearchService.removeProduct(productId);
    return ApiResponse.ok();
  }
}
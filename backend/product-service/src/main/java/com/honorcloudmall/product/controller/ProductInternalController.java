package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.service.ProductCatalogService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/internal")
public class ProductInternalController {
  private final ProductCatalogService catalogService;

  public ProductInternalController(ProductCatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @PostMapping("/sales")
  public ApiResponse<Void> sales(@RequestParam Long skuId, @RequestParam int quantity) {
    catalogService.incrementSalesBySku(skuId, quantity);
    return ApiResponse.ok();
  }
}
package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.service.MallCatalogService;
import com.honorcloudmall.product.service.ProductCatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/internal")
public class ProductInternalController {
  private final ProductCatalogService catalogService;
  private final MallCatalogService mallCatalogService;

  public ProductInternalController(ProductCatalogService catalogService, MallCatalogService mallCatalogService) {
    this.catalogService = catalogService;
    this.mallCatalogService = mallCatalogService;
  }

  @GetMapping("/shops/owner/{userId}")
  public ApiResponse<Shop> shopByOwner(@PathVariable Long userId) {
    return ApiResponse.ok(mallCatalogService.shopByOwner(userId));
  }

  @PostMapping("/sales")
  public ApiResponse<Void> sales(@RequestParam Long skuId, @RequestParam int quantity) {
    catalogService.incrementSalesBySku(skuId, quantity);
    return ApiResponse.ok();
  }

  @GetMapping("/shops/{shopId}/sku-ids")
  public ApiResponse<java.util.List<Long>> skuIdsByShop(@PathVariable Long shopId) {
    return ApiResponse.ok(catalogService.listSkuIdsByShop(shopId));
  }
}
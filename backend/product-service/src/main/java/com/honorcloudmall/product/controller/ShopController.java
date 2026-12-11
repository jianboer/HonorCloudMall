package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.dto.ShopHealthDto;
import com.honorcloudmall.product.service.MallCatalogService;
import com.honorcloudmall.product.service.ShopHealthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/shops")
public class ShopController {
  private final MallCatalogService mallCatalogService;
  private final ShopHealthService shopHealthService;

  public ShopController(MallCatalogService mallCatalogService, ShopHealthService shopHealthService) {
    this.mallCatalogService = mallCatalogService;
    this.shopHealthService = shopHealthService;
  }

  @GetMapping
  public ApiResponse<PageResult<Shop>> list(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String keyword) {
    return ApiResponse.ok(mallCatalogService.listShops(page, size, keyword));
  }

  @GetMapping("/{id}")
  public ApiResponse<Shop> detail(@PathVariable Long id) {
    return ApiResponse.ok(mallCatalogService.getShop(id));
  }

  @GetMapping("/{id}/health")
  public ApiResponse<ShopHealthDto> health(@PathVariable Long id) {
    return ApiResponse.ok(shopHealthService.health(id));
  }

  @GetMapping("/{id}/products")
  public ApiResponse<PageResult<Product>> products(
      @PathVariable Long id,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size) {
    return ApiResponse.ok(mallCatalogService.searchProducts(page, size, null, null, null, id, null, null, null, true));
  }
}
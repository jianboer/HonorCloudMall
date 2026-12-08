package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.product.domain.Category;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Sku;
import com.honorcloudmall.product.dto.ProductDetailDto;
import com.honorcloudmall.product.dto.ProductSaveRequest;
import com.honorcloudmall.product.service.ProductCatalogService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {
  private final ProductCatalogService catalogService;

  public ProductController(ProductCatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @GetMapping("/categories")
  public ApiResponse<List<Category>> categories() {
    return ApiResponse.ok(catalogService.categories());
  }

  @GetMapping
  public ApiResponse<PageResult<Product>> page(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String keyword) {
    return ApiResponse.ok(catalogService.pageProducts(page, size, keyword));
  }

  @GetMapping("/{id}")
  public ApiResponse<ProductDetailDto> detail(@PathVariable Long id) {
    return ApiResponse.ok(catalogService.detail(id));
  }

  @GetMapping("/skus/{skuId}")
  public ApiResponse<Sku> sku(@PathVariable Long skuId) {
    return ApiResponse.ok(catalogService.getSku(skuId));
  }

  @PostMapping("/admin/save")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Long> save(@Valid @RequestBody ProductSaveRequest request) {
    return ApiResponse.ok(catalogService.saveProduct(request));
  }

  @PostMapping("/admin/{id}/status")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Void> status(@PathVariable Long id, @RequestParam int status) {
    catalogService.updateStatus(id, status);
    return ApiResponse.ok();
  }
}
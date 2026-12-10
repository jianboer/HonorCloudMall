package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.domain.SpecAttr;
import com.honorcloudmall.product.domain.SpecAttrValue;
import com.honorcloudmall.product.dto.BrandSaveRequest;
import com.honorcloudmall.product.dto.CategorySaveRequest;
import com.honorcloudmall.product.dto.CategoryTreeNode;
import com.honorcloudmall.product.service.MallCatalogService;
import com.honorcloudmall.common.core.result.PageResult;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/admin/platform")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class PlatformCatalogController {
  private final MallCatalogService mallCatalogService;

  public PlatformCatalogController(MallCatalogService mallCatalogService) {
    this.mallCatalogService = mallCatalogService;
  }

  @PostMapping("/brands")
  public ApiResponse<Long> brand(@Valid @RequestBody BrandSaveRequest request) {
    return ApiResponse.ok(mallCatalogService.saveBrand(request.name(), request.shopId(), request.logoUrl()));
  }

  @PostMapping("/brands/update")
  public ApiResponse<Void> updateBrand(
      @RequestParam Long id,
      @Valid @RequestBody BrandSaveRequest request) {
    mallCatalogService.updateBrand(id, request.name(), request.shopId(), request.logoUrl());
    return ApiResponse.ok();
  }

  @DeleteMapping("/brands")
  public ApiResponse<Void> deleteBrand(@RequestParam Long id) {
    mallCatalogService.deleteBrand(id);
    return ApiResponse.ok();
  }

  @GetMapping("/brands")
  public ApiResponse<List<Brand>> brands() {
    return ApiResponse.ok(mallCatalogService.brands());
  }

  @GetMapping("/shops")
  public ApiResponse<List<Shop>> shops() {
    return ApiResponse.ok(mallCatalogService.allShops());
  }

  @PostMapping("/shops")
  public ApiResponse<Long> shop(@RequestBody Shop shop) {
    return ApiResponse.ok(mallCatalogService.saveShop(shop));
  }

  @PostMapping("/shops/update")
  public ApiResponse<Void> updateShop(@RequestParam Long id, @RequestBody Shop shop) {
    mallCatalogService.updateShop(id, shop);
    return ApiResponse.ok();
  }

  @PostMapping("/shops/audit")
  public ApiResponse<Void> auditShop(@RequestParam Long shopId, @RequestParam int status) {
    mallCatalogService.auditShop(shopId, status);
    return ApiResponse.ok();
  }

  @PostMapping("/hot-keywords")
  public ApiResponse<Long> hotKeyword(@RequestParam String keyword) {
    return ApiResponse.ok(mallCatalogService.saveHotKeyword(keyword, 0L));
  }

  @PostMapping("/attrs")
  public ApiResponse<Long> attr(@RequestBody Map<String, Object> body) {
    String name = (String) body.get("name");
    @SuppressWarnings("unchecked")
    List<String> values = (List<String>) body.get("values");
    return ApiResponse.ok(mallCatalogService.saveSpecAttr(name, values));
  }

  @GetMapping("/attrs")
  public ApiResponse<List<SpecAttr>> attrs() {
    return ApiResponse.ok(mallCatalogService.listAttrs());
  }

  @GetMapping("/attrs/values")
  public ApiResponse<List<SpecAttrValue>> attrValues(@RequestParam Long attrId) {
    return ApiResponse.ok(mallCatalogService.listAttrValues(attrId));
  }

  @GetMapping("/categories/tree")
  public ApiResponse<List<CategoryTreeNode>> categoryTree() {
    return ApiResponse.ok(mallCatalogService.categoryTree());
  }

  @PostMapping("/categories")
  public ApiResponse<Long> category(@Valid @RequestBody CategorySaveRequest request) {
    return ApiResponse.ok(mallCatalogService.saveCategory(request.name(), request.parentId(), request.sortOrder()));
  }

  @DeleteMapping("/categories")
  public ApiResponse<Void> deleteCategory(@RequestParam Long id) {
    mallCatalogService.deleteCategory(id);
    return ApiResponse.ok();
  }

  @GetMapping("/products/pending")
  public ApiResponse<PageResult<Product>> pendingProducts(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ApiResponse.ok(mallCatalogService.pendingProducts(page, size));
  }

  @PostMapping("/products/audit")
  public ApiResponse<Void> auditProduct(@RequestParam Long productId, @RequestParam boolean pass) {
    mallCatalogService.auditProduct(productId, pass);
    return ApiResponse.ok();
  }
}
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
import com.honorcloudmall.product.dto.SkuChoiceStatDto;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.dto.CategoryTreeNode;
import com.honorcloudmall.product.service.MallCatalogService;
import com.honorcloudmall.product.service.ProductCatalogService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.honorcloudmall.product.domain.SearchHistory;
import com.honorcloudmall.product.service.SearchHistoryService;
import com.honorcloudmall.product.service.FootprintService;

@RestController
@RequestMapping("/api/products")
public class ProductController {
  private final ProductCatalogService catalogService;
  private final MallCatalogService mallCatalogService;
  private final SearchHistoryService searchHistoryService;
  private final FootprintService footprintService;

  public ProductController(
      ProductCatalogService catalogService,
      MallCatalogService mallCatalogService,
      SearchHistoryService searchHistoryService,
      FootprintService footprintService) {
    this.catalogService = catalogService;
    this.mallCatalogService = mallCatalogService;
    this.searchHistoryService = searchHistoryService;
    this.footprintService = footprintService;
  }

  @GetMapping("/categories")
  public ApiResponse<List<Category>> categories() {
    return ApiResponse.ok(catalogService.categories());
  }

  @GetMapping("/categories/tree")
  public ApiResponse<List<CategoryTreeNode>> categoryTree() {
    return ApiResponse.ok(mallCatalogService.categoryTree());
  }

  @GetMapping("/brands")
  public ApiResponse<List<Brand>> brands() {
    return ApiResponse.ok(mallCatalogService.brands());
  }

  @GetMapping
  public ApiResponse<PageResult<Product>> page(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) Long categoryId,
      @RequestParam(required = false) Long brandId,
      @RequestParam(required = false) Long shopId,
      @RequestParam(required = false) BigDecimal minPrice,
      @RequestParam(required = false) BigDecimal maxPrice,
      @RequestParam(required = false) String sort,
      @RequestHeader(value = ServiceConstants.HEADER_USER_ID, required = false) Long userId) {
    if (keyword != null && !keyword.isBlank()) {
      searchHistoryService.log(userId, keyword);
    }
    return ApiResponse.ok(mallCatalogService.searchProducts(page, size, keyword, categoryId, brandId, shopId, minPrice, maxPrice, sort));
  }

  @GetMapping("/search/history")
  public ApiResponse<List<SearchHistory>> searchHistory(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(searchHistoryService.recent(userId));
  }

  @GetMapping("/{id}")
  public ApiResponse<ProductDetailDto> detail(
      @PathVariable Long id,
      @RequestHeader(value = ServiceConstants.HEADER_USER_ID, required = false) Long userId) {
    footprintService.record(userId, id);
    return ApiResponse.ok(catalogService.detail(id));
  }

  /** 别人怎么选：规格购买占比 */
  @GetMapping("/{id}/sku-choice-stats")
  public ApiResponse<List<SkuChoiceStatDto>> skuChoiceStats(@PathVariable Long id) {
    return ApiResponse.ok(catalogService.skuChoiceStats(id));
  }

  @GetMapping("/skus/{skuId}")
  public ApiResponse<Sku> sku(@PathVariable Long skuId) {
    return ApiResponse.ok(catalogService.getSku(skuId));
  }

  @PostMapping("/admin/save")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Long> save(@Valid @RequestBody ProductSaveRequest request) {
    Long id = catalogService.saveProduct(request);
    mallCatalogService.markNewArrival(id);
    return ApiResponse.ok(id);
  }

  @PostMapping("/admin/{id}/status")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Void> status(@PathVariable Long id, @RequestParam int status) {
    catalogService.updateStatus(id, status);
    return ApiResponse.ok();
  }
}
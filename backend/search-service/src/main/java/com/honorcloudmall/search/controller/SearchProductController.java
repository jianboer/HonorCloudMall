package com.honorcloudmall.search.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.service.ProductSearchService;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 前台搜索（对标 mall-search `/esProduct/search`） */
@RestController
@RequestMapping("/api/search")
public class SearchProductController {
  private final ProductSearchService productSearchService;

  public SearchProductController(ProductSearchService productSearchService) {
    this.productSearchService = productSearchService;
  }

  @GetMapping("/products")
  public ApiResponse<PageResult<SearchProductIndex>> search(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) Long brandId,
      @RequestParam(required = false) Long categoryId,
      @RequestParam(required = false) Long shopId,
      @RequestParam(required = false) BigDecimal minPrice,
      @RequestParam(required = false) BigDecimal maxPrice,
      @RequestParam(required = false, defaultValue = "0") Integer sort,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "12") int size) {
    return ApiResponse.ok(
        productSearchService.search(keyword, brandId, categoryId, shopId, minPrice, maxPrice, sort, page, size));
  }

  @GetMapping("/products/simple")
  public ApiResponse<PageResult<SearchProductIndex>> simple(
      @RequestParam(required = false) String keyword,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "12") int size) {
    return ApiResponse.ok(productSearchService.search(keyword, null, null, null, null, null, 0, page, size));
  }
}
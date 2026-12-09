package com.honorcloudmall.search.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.search.service.ProductSearchService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 搜索运维（对标 mall-search `importAll`） */
@RestController
@RequestMapping("/api/search/admin")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class SearchAdminController {
  private final ProductSearchService productSearchService;

  public SearchAdminController(ProductSearchService productSearchService) {
    this.productSearchService = productSearchService;
  }

  @PostMapping("/import-all")
  public ApiResponse<Integer> importAll() {
    return ApiResponse.ok(productSearchService.importAll());
  }
}
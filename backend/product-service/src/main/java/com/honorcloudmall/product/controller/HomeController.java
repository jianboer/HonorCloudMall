package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.domain.HotKeyword;
import com.honorcloudmall.product.domain.NavEntry;
import com.honorcloudmall.product.service.MallCatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/home")
public class HomeController {
  private final MallCatalogService mallCatalogService;

  public HomeController(MallCatalogService mallCatalogService) {
    this.mallCatalogService = mallCatalogService;
  }

  @GetMapping("/nav")
  public ApiResponse<List<NavEntry>> nav() {
    return ApiResponse.ok(mallCatalogService.navEntries());
  }

  @GetMapping("/hot-keywords")
  public ApiResponse<List<HotKeyword>> hotKeywords(@RequestParam(required = false) Long shopId) {
    return ApiResponse.ok(mallCatalogService.hotKeywords(shopId));
  }
}
package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.domain.HotKeyword;
import com.honorcloudmall.product.domain.NavEntry;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.domain.Subject;
import com.honorcloudmall.product.dto.HomeContentDto;
import com.honorcloudmall.product.dto.SubjectDetailDto;
import com.honorcloudmall.product.service.HomeContentService;
import com.honorcloudmall.product.service.MallCatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/home")
public class HomeController {
  private final MallCatalogService mallCatalogService;
  private final HomeContentService homeContentService;

  public HomeController(MallCatalogService mallCatalogService, HomeContentService homeContentService) {
    this.mallCatalogService = mallCatalogService;
    this.homeContentService = homeContentService;
  }

  @GetMapping("/content")
  public ApiResponse<HomeContentDto> content() {
    return ApiResponse.ok(homeContentService.content());
  }

  @GetMapping("/hot-products")
  public ApiResponse<List<Product>> hotProducts(@RequestParam(defaultValue = "6") int size) {
    return ApiResponse.ok(homeContentService.hotProducts(size));
  }

  @GetMapping("/new-products")
  public ApiResponse<List<Product>> newProducts(@RequestParam(defaultValue = "6") int size) {
    return ApiResponse.ok(homeContentService.newProducts(size));
  }

  @GetMapping("/recommend-products")
  public ApiResponse<List<Product>> recommendProducts(@RequestParam(defaultValue = "6") int size) {
    return ApiResponse.ok(homeContentService.recommendProducts(size));
  }

  @GetMapping("/subjects")
  public ApiResponse<List<Subject>> subjects(@RequestParam(defaultValue = "8") int size) {
    return ApiResponse.ok(homeContentService.listSubjects(size));
  }

  @GetMapping("/subjects/{id}")
  public ApiResponse<SubjectDetailDto> subjectDetail(@PathVariable Long id) {
    return ApiResponse.ok(homeContentService.subjectDetail(id));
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
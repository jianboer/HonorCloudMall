package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.product.domain.Brand;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.domain.SpecAttr;
import com.honorcloudmall.product.domain.SpecAttrValue;
import com.honorcloudmall.product.service.MallCatalogService;
import java.util.List;
import java.util.Map;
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
  public ApiResponse<Long> brand(@RequestParam String name) {
    return ApiResponse.ok(mallCatalogService.saveBrand(name));
  }

  @GetMapping("/brands")
  public ApiResponse<List<Brand>> brands() {
    return ApiResponse.ok(mallCatalogService.brands());
  }

  @PostMapping("/shops")
  public ApiResponse<Long> shop(@RequestBody Shop shop) {
    return ApiResponse.ok(mallCatalogService.saveShop(shop));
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
}
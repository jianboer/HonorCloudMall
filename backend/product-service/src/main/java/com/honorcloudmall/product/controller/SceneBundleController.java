package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.dto.SceneBundleDto;
import com.honorcloudmall.product.dto.SceneBundleItemDto;
import com.honorcloudmall.product.service.SceneBundleService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/scene-bundles")
public class SceneBundleController {
  private final SceneBundleService sceneBundleService;

  public SceneBundleController(SceneBundleService sceneBundleService) {
    this.sceneBundleService = sceneBundleService;
  }

  @GetMapping
  public ApiResponse<List<SceneBundleDto>> list() {
    return ApiResponse.ok(sceneBundleService.listActive());
  }

  @GetMapping("/{code}")
  public ApiResponse<SceneBundleDto> detail(@PathVariable String code) {
    return ApiResponse.ok(sceneBundleService.getByCode(code));
  }

  @PostMapping("/{bundleId}/add-cart")
  public ApiResponse<Map<String, Object>> addCart(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long bundleId) {
    List<SceneBundleItemDto> items = sceneBundleService.itemsForCart(bundleId);
    return ApiResponse.ok(Map.of("userId", userId, "items", items, "hint", "请在前端逐条加入购物车或调用 trade cart API"));
  }
}
package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.RemoteProductWire;
import java.util.List;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "product-service",
    contextId = "searchProductRecommend",
    fallback = ProductRecommendClientFallback.class)
public interface ProductRecommendClient {
  @GetMapping("/api/products/internal/users/{userId}/footprints")
  ApiResponse<List<RemoteProductWire>> footprints(
      @PathVariable("userId") Long userId, @RequestParam(value = "limit", defaultValue = "30") int limit);

  @PostMapping("/api/products/internal/skus/resolve")
  ApiResponse<List<Map<String, Object>>> resolveSkus(@RequestBody Map<String, Object> body);

  @PostMapping("/api/products/internal/products/default-skus")
  ApiResponse<List<Map<String, Object>>> defaultSkus(@RequestBody Map<String, Object> body);
}

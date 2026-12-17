package com.honorcloudmall.product.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "search-service", contextId = "productSearchIndex", fallback = SearchIndexClientFallback.class)
public interface SearchIndexClient {
  @PostMapping("/api/search/internal/products/{productId}/sync")
  ApiResponse<Void> sync(@PathVariable Long productId);

  @DeleteMapping("/api/search/internal/products/{productId}")
  ApiResponse<Void> remove(@PathVariable Long productId);
}
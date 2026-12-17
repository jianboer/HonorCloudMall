package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.RemoteCatalogProduct;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service", contextId = "searchProductCatalog", fallback = ProductCatalogClientFallback.class)
public interface ProductCatalogClient {
  @GetMapping("/api/products/internal/catalog/page")
  ApiResponse<PageResult<RemoteCatalogProduct>> catalogPage(
      @RequestParam("page") int page,
      @RequestParam("size") int size);

  @GetMapping("/api/products/internal/catalog/{productId}")
  ApiResponse<RemoteCatalogProduct> catalogProduct(@PathVariable Long productId);
}
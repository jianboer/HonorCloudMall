package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service", contextId = "productInternalClient", fallback = ProductInternalClientFallback.class)
public interface ProductInternalClient {
  @PostMapping("/api/products/internal/sales")
  ApiResponse<Void> bumpSales(@RequestParam("skuId") Long skuId, @RequestParam("quantity") int quantity);
}
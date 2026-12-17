package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.RemoteShop;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", contextId = "productShopClient", fallback = ProductShopClientFallback.class)
public interface ProductShopClient {
  @GetMapping("/api/products/internal/shops/owner/{userId}")
  ApiResponse<RemoteShop> shopByOwner(@PathVariable("userId") Long userId);
}
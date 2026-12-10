package com.honorcloudmall.inventory.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.inventory.client.dto.RemoteShop;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service", fallback = ProductInternalClientFallback.class)
public interface ProductInternalClient {
  @GetMapping("/api/products/internal/shops/owner/{userId}")
  ApiResponse<RemoteShop> shopByOwner(@PathVariable("userId") Long userId);

  @GetMapping("/api/products/internal/shops/resolve")
  ApiResponse<RemoteShop> resolveShop(
      @RequestParam("userId") Long userId, @RequestParam(value = "shopId", required = false) Long shopId);

  @GetMapping("/api/products/internal/shops/{shopId}/sku-ids")
  ApiResponse<List<Long>> skuIdsByShop(@PathVariable("shopId") Long shopId);
}
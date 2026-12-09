package com.honorcloudmall.product.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.client.dto.RemoteSkuStock;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service", contextId = "productInventoryStock")
public interface InventoryStockClient {

  @GetMapping("/api/inventory/{skuId}")
  ApiResponse<RemoteSkuStock> stock(@PathVariable("skuId") Long skuId);
}
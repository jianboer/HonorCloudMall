package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.RemoteStock;
import com.honorcloudmall.trade.client.dto.DeductStockRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service", fallback = InventoryClientFallback.class)
public interface InventoryClient {
  @GetMapping("/api/inventory/{skuId}")
  ApiResponse<RemoteStock> getStock(@PathVariable("skuId") Long skuId);

  @PostMapping("/api/inventory/deduct")
  ApiResponse<Void> deduct(@RequestBody DeductStockRequest request);

  @PostMapping("/api/inventory/restock")
  ApiResponse<Void> restock(@RequestBody DeductStockRequest request);
}
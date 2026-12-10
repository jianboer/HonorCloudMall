package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.AgentSkuStockWire;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "inventory-service",
    contextId = "searchMerchantInventoryAgent",
    fallback = MerchantInventoryAgentClientFallback.class)
public interface MerchantInventoryAgentClient {
  @GetMapping("/api/inventory/merchant/low-stock")
  ApiResponse<List<AgentSkuStockWire>> lowStock(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(required = false) Long shopId,
      @RequestParam(defaultValue = "10") int threshold,
      @RequestParam(defaultValue = "30") int limit);
}
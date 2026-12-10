package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentOrderWire;
import com.honorcloudmall.search.client.dto.AgentRobustnessWire;
import com.honorcloudmall.search.client.dto.AgentShipRequest;
import com.honorcloudmall.search.client.dto.AgentTradeStatsWire;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "trade-service",
    contextId = "searchPlatformTradeAdminAgent",
    fallback = PlatformTradeAdminAgentClientFallback.class)
public interface PlatformTradeAdminAgentClient {
  @GetMapping("/api/trade/admin/stats")
  ApiResponse<AgentTradeStatsWire> stats(@RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role);

  @GetMapping("/api/trade/admin/robustness-stats")
  ApiResponse<AgentRobustnessWire> robustness(@RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role);

  @GetMapping("/api/trade/admin/orders")
  ApiResponse<PageResult<AgentOrderWire>> orders(
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size);

  @PostMapping("/api/trade/admin/orders/{orderId}/ship")
  ApiResponse<AgentOrderWire> ship(
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @PathVariable("orderId") Long orderId,
      @RequestBody AgentShipRequest request);
}
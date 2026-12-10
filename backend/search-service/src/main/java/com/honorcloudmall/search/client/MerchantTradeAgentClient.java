package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentMerchantStatsWire;
import com.honorcloudmall.search.client.dto.AgentOrderWire;
import com.honorcloudmall.search.client.dto.AgentShipRequest;
import java.util.List;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "trade-service",
    contextId = "searchMerchantTradeAgent",
    fallback = MerchantTradeAgentClientFallback.class)
public interface MerchantTradeAgentClient {
  @GetMapping("/api/merchant/orders/stats")
  ApiResponse<AgentMerchantStatsWire> stats(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(required = false) Long shopId);

  @GetMapping("/api/merchant/orders")
  ApiResponse<PageResult<AgentOrderWire>> orders(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(required = false) Long shopId,
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size);

  @GetMapping("/api/merchant/orders/{orderId}/fulfillments")
  ApiResponse<List<Map<String, Object>>> fulfillments(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(required = false) Long shopId,
      @PathVariable("orderId") Long orderId);

  @PostMapping("/api/merchant/orders/{orderId}/ship")
  ApiResponse<AgentOrderWire> ship(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @RequestParam(required = false) Long shopId,
      @PathVariable("orderId") Long orderId,
      @RequestBody AgentShipRequest request);
}
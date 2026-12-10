package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentCartAddRequest;
import com.honorcloudmall.search.client.dto.AgentCartUpdateRequest;
import com.honorcloudmall.search.client.dto.AgentCreateOrderRequest;
import com.honorcloudmall.search.client.dto.AgentDirectOrderRequest;
import com.honorcloudmall.search.client.dto.AgentFlashOrderRequest;
import com.honorcloudmall.search.client.dto.AgentLogisticsWire;
import com.honorcloudmall.search.client.dto.AgentOrderDetailWire;
import com.honorcloudmall.search.client.dto.AgentOrderWire;
import com.honorcloudmall.search.client.dto.AgentCartLineWire;
import com.honorcloudmall.search.client.dto.AgentOrderPreviewWire;
import com.honorcloudmall.search.client.dto.AgentSeckillOrderRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "trade-service", contextId = "searchTradeAgent", fallback = TradeAgentClientFallback.class)
public interface TradeAgentClient {
  @GetMapping("/api/trade/cart/details")
  ApiResponse<java.util.List<AgentCartLineWire>> cartDetails(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId);

  @PostMapping("/api/trade/cart")
  ApiResponse<Void> addCart(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody AgentCartAddRequest request);

  @PutMapping("/api/trade/cart")
  ApiResponse<Void> updateCart(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody AgentCartUpdateRequest request);

  @DeleteMapping("/api/trade/cart/{skuId}")
  ApiResponse<Void> removeCart(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable("skuId") Long skuId);

  @GetMapping("/api/trade/cart/count")
  ApiResponse<Integer> cartCount(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId);

  @PostMapping("/api/trade/cart/preview")
  ApiResponse<AgentOrderPreviewWire> preview(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody(required = false) AgentCreateOrderRequest request);

  @PostMapping("/api/trade/orders")
  ApiResponse<AgentOrderDetailWire> createOrder(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @RequestBody(required = false) AgentCreateOrderRequest request);

  @PostMapping("/api/trade/orders/direct")
  ApiResponse<AgentOrderDetailWire> directOrder(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @RequestBody AgentDirectOrderRequest request);

  @PostMapping("/api/trade/orders/seckill")
  ApiResponse<AgentOrderDetailWire> seckillOrder(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @RequestBody AgentSeckillOrderRequest request);

  @PostMapping("/api/trade/orders/flash")
  ApiResponse<AgentOrderDetailWire> flashOrder(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @RequestBody AgentFlashOrderRequest request);

  @PostMapping("/api/trade/orders/{orderId}/pay")
  ApiResponse<AgentOrderWire> pay(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @RequestParam(defaultValue = "MOCK") String payChannel,
      @PathVariable("orderId") Long orderId);

  @GetMapping("/api/trade/orders")
  ApiResponse<PageResult<AgentOrderWire>> orders(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String keyword,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "5") int size);

  @GetMapping("/api/trade/orders/{orderId}")
  ApiResponse<AgentOrderDetailWire> orderDetail(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable("orderId") Long orderId);

  @PostMapping("/api/trade/orders/{orderId}/cancel")
  ApiResponse<AgentOrderWire> cancelOrder(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable("orderId") Long orderId);

  @PostMapping("/api/trade/orders/{orderId}/confirm")
  ApiResponse<AgentOrderWire> confirmOrder(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable("orderId") Long orderId);

  @GetMapping("/api/trade/orders/{orderId}/logistics")
  ApiResponse<AgentLogisticsWire> logistics(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable("orderId") Long orderId);
}
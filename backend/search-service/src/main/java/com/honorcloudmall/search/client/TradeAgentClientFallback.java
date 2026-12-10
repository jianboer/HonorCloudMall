package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentCartAddRequest;
import com.honorcloudmall.search.client.dto.AgentCartUpdateRequest;
import com.honorcloudmall.search.client.dto.AgentCreateOrderRequest;
import com.honorcloudmall.search.client.dto.AgentDirectOrderRequest;
import com.honorcloudmall.search.client.dto.AgentFlashOrderRequest;
import com.honorcloudmall.search.client.dto.AgentLogisticsWire;
import com.honorcloudmall.search.client.dto.AgentOrderDetailWire;
import com.honorcloudmall.search.client.dto.AgentOrderPreviewWire;
import com.honorcloudmall.search.client.dto.AgentOrderWire;
import com.honorcloudmall.search.client.dto.AgentCartLineWire;
import com.honorcloudmall.search.client.dto.AgentSeckillOrderRequest;
import org.springframework.stereotype.Component;

@Component
public class TradeAgentClientFallback implements TradeAgentClient {
  @Override
  public ApiResponse<java.util.List<AgentCartLineWire>> cartDetails(Long userId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<Void> addCart(Long userId, AgentCartAddRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<Void> updateCart(Long userId, AgentCartUpdateRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<Void> removeCart(Long userId, Long skuId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<Integer> cartCount(Long userId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderPreviewWire> preview(Long userId, AgentCreateOrderRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderDetailWire> createOrder(Long userId, String idempotentKey, AgentCreateOrderRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderDetailWire> directOrder(Long userId, String idempotentKey, AgentDirectOrderRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderDetailWire> seckillOrder(Long userId, String idempotentKey, AgentSeckillOrderRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderDetailWire> flashOrder(Long userId, String idempotentKey, AgentFlashOrderRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderWire> pay(Long userId, String idempotentKey, String payChannel, Long orderId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<PageResult<AgentOrderWire>> orders(Long userId, String status, String keyword, int page, int size) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderDetailWire> orderDetail(Long userId, Long orderId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderWire> cancelOrder(Long userId, Long orderId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderWire> confirmOrder(Long userId, Long orderId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentLogisticsWire> logistics(Long userId, Long orderId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }
}
package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentMerchantStatsWire;
import com.honorcloudmall.search.client.dto.AgentOrderWire;
import com.honorcloudmall.search.client.dto.AgentShipRequest;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class MerchantTradeAgentClientFallback implements MerchantTradeAgentClient {
  @Override
  public ApiResponse<AgentMerchantStatsWire> stats(Long userId, String role, Long shopId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<PageResult<AgentOrderWire>> orders(Long userId, String role, Long shopId, String status, int page, int size) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<List<Map<String, Object>>> fulfillments(Long userId, String role, Long shopId, Long orderId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderWire> ship(Long userId, String role, String idempotentKey, Long shopId, Long orderId, AgentShipRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }
}
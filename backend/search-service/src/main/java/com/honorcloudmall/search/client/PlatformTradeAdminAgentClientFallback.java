package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentOrderWire;
import com.honorcloudmall.search.client.dto.AgentRobustnessWire;
import com.honorcloudmall.search.client.dto.AgentShipRequest;
import com.honorcloudmall.search.client.dto.AgentTradeStatsWire;
import org.springframework.stereotype.Component;

@Component
public class PlatformTradeAdminAgentClientFallback implements PlatformTradeAdminAgentClient {
  @Override
  public ApiResponse<AgentTradeStatsWire> stats(String role) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentRobustnessWire> robustness(String role) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<PageResult<AgentOrderWire>> orders(String role, String status, int page, int size) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }

  @Override
  public ApiResponse<AgentOrderWire> ship(String role, String idempotentKey, Long orderId, AgentShipRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务不可用");
  }
}
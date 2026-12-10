package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentAfterSaleWire;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class PlatformAftersaleAdminAgentClientFallback implements PlatformAftersaleAdminAgentClient {
  @Override
  public ApiResponse<PageResult<AgentAfterSaleWire>> requests(String role, String status, int page, int size) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "售后服务不可用");
  }

  @Override
  public ApiResponse<Void> approve(String role, Long id, boolean pass) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "售后服务不可用");
  }

  @Override
  public ApiResponse<Void> refund(String role, Long id, BigDecimal amount) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "售后服务不可用");
  }
}
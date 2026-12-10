package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.AgentAddressWire;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class IdentityAgentClientFallback implements IdentityAgentClient {
  @Override
  public ApiResponse<List<AgentAddressWire>> listAddresses(Long userId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "用户服务不可用");
  }
}
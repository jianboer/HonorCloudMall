package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.AgentSkuStockWire;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MerchantInventoryAgentClientFallback implements MerchantInventoryAgentClient {
  @Override
  public ApiResponse<List<AgentSkuStockWire>> lowStock(Long userId, String role, Long shopId, int threshold, int limit) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "库存服务不可用");
  }
}
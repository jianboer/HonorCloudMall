package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentProductWire;
import com.honorcloudmall.search.client.dto.AgentShopWire;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PlatformProductAdminAgentClientFallback implements PlatformProductAdminAgentClient {
  @Override
  public ApiResponse<List<AgentShopWire>> shops(String role) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }

  @Override
  public ApiResponse<PageResult<AgentProductWire>> pendingProducts(String role, int page, int size) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }

  @Override
  public ApiResponse<Void> auditProduct(String role, Long productId, boolean pass) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }

  @Override
  public ApiResponse<Void> auditShop(String role, Long shopId, int status) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }
}
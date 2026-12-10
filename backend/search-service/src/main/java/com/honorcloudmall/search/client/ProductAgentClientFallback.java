package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.AgentProductDetailWire;
import com.honorcloudmall.search.client.dto.AgentSceneBundleWire;
import com.honorcloudmall.search.client.dto.AgentSkuWire;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProductAgentClientFallback implements ProductAgentClient {
  @Override
  public ApiResponse<AgentProductDetailWire> productDetail(Long id) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }

  @Override
  public ApiResponse<AgentSkuWire> sku(Long skuId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }

  @Override
  public ApiResponse<List<AgentSceneBundleWire>> sceneBundles() {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }
}
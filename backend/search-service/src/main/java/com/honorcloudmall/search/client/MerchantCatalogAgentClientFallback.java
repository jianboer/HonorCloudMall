package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentProductWire;
import com.honorcloudmall.search.client.dto.AgentReviewWire;
import com.honorcloudmall.search.client.dto.AgentShopWire;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class MerchantCatalogAgentClientFallback implements MerchantCatalogAgentClient {
  @Override
  public ApiResponse<List<AgentShopWire>> shops(Long userId, String role) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }

  @Override
  public ApiResponse<PageResult<AgentProductWire>> products(Long userId, String role, Long shopId, int page, int size) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }

  @Override
  public ApiResponse<List<Map<String, Object>>> banners(Long userId, String role, Long shopId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }

  @Override
  public ApiResponse<List<AgentReviewWire>> reviews(Long userId, String role, Long shopId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }

  @Override
  public ApiResponse<Void> replyReview(Long userId, String role, Long shopId, Long reviewId, Map<String, String> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "商品服务不可用");
  }
}
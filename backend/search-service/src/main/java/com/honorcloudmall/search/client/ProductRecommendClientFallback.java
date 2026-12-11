package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.RemoteProductWire;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ProductRecommendClientFallback implements ProductRecommendClient {
  @Override
  public ApiResponse<List<RemoteProductWire>> footprints(Long userId, int limit) {
    return ApiResponse.ok(List.of());
  }

  @Override
  public ApiResponse<List<Map<String, Object>>> resolveSkus(Map<String, Object> body) {
    return ApiResponse.ok(List.of());
  }

  @Override
  public ApiResponse<List<Map<String, Object>>> defaultSkus(Map<String, Object> body) {
    return ApiResponse.ok(List.of());
  }
}

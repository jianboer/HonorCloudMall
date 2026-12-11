package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.RemoteOrderItemWire;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TradeRecommendClientFallback implements TradeRecommendClient {
  @Override
  public ApiResponse<List<RemoteOrderItemWire>> purchasedItems(Long userId, int limit) {
    return ApiResponse.ok(List.of());
  }

  @Override
  public ApiResponse<List<List<Long>>> orderBaskets(int limit) {
    return ApiResponse.ok(List.of());
  }
}

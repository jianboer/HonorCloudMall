package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.RemoteOrderItemWire;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "trade-service",
    contextId = "searchTradeRecommend",
    fallback = TradeRecommendClientFallback.class)
public interface TradeRecommendClient {
  @GetMapping("/api/trade/internal/users/{userId}/purchased-items")
  ApiResponse<List<RemoteOrderItemWire>> purchasedItems(
      @PathVariable("userId") Long userId, @RequestParam(value = "limit", defaultValue = "30") int limit);

  @GetMapping("/api/trade/internal/recommend/order-baskets")
  ApiResponse<List<List<Long>>> orderBaskets(@RequestParam(value = "limit", defaultValue = "80") int limit);
}

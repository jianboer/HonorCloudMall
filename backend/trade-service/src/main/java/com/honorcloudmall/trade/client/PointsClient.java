package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "identity-service", contextId = "tradePointsClient", fallback = PointsClientFallback.class)
public interface PointsClient {
  @PostMapping("/api/users/points/internal/earn")
  ApiResponse<Void> earn(@RequestBody Map<String, Object> body);

  @PostMapping("/api/users/points/internal/spend")
  ApiResponse<Void> spend(@RequestBody Map<String, Object> body);
}
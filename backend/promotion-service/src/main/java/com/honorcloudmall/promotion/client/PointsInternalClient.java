package com.honorcloudmall.promotion.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "identity-service", contextId = "promotionPointsClient", fallback = PointsInternalClientFallback.class)
public interface PointsInternalClient {
  @PostMapping("/api/users/points/internal/spend")
  ApiResponse<Void> spend(@RequestBody Map<String, Object> body);
}
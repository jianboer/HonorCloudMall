package com.honorcloudmall.product.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "trade-service", contextId = "productTradePurchase", fallback = TradePurchaseClientFallback.class)
public interface TradePurchaseClient {
  @PostMapping("/api/trade/internal/purchased-check")
  ApiResponse<Boolean> purchasedCheck(@RequestBody Map<String, Object> body);
}
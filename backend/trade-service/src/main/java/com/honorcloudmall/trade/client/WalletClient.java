package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "identity-service", contextId = "tradeWalletClient", fallback = WalletClientFallback.class)
public interface WalletClient {
  @PostMapping("/api/users/wallet/internal/pay")
  ApiResponse<Void> pay(@RequestBody Map<String, Object> body);

  @PostMapping("/api/users/wallet/internal/refund")
  ApiResponse<Void> refund(@RequestBody Map<String, Object> body);
}
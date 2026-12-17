package com.honorcloudmall.aftersale.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "trade-service", contextId = "aftersaleTradeOrder", fallback = TradeOrderClientFallback.class)
public interface TradeOrderClient {
  @PostMapping("/api/trade/internal/aftersale-eligibility")
  ApiResponse<Eligibility> eligibility(@RequestBody Map<String, Object> body);

  record Eligibility(boolean eligible, String orderStatus, String message) {}
}
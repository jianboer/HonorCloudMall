package com.honorcloudmall.aftersale.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "trade-service", contextId = "aftersaleTradeRefund", fallback = TradeRefundClientFallback.class)
public interface TradeRefundClient {
  @PostMapping("/api/trade/internal/aftersale-refund")
  ApiResponse<Void> refund(@RequestBody Map<String, Object> body);
}
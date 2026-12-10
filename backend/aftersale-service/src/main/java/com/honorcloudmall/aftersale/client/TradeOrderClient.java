package com.honorcloudmall.aftersale.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import java.math.BigDecimal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "trade-service", contextId = "aftersaleTradeOrder", fallback = TradeOrderClientFallback.class)
public interface TradeOrderClient {
  @PostMapping("/api/trade/internal/aftersale-eligibility")
  ApiResponse<Eligibility> eligibility(@RequestBody Map<String, Object> body);

  @GetMapping("/api/trade/internal/orders/{orderId}/consult-snapshot")
  ApiResponse<ConsultSnapshot> consultSnapshot(
      @PathVariable("orderId") Long orderId, @RequestParam("userId") Long userId);

  record Eligibility(boolean eligible, String orderStatus, String message) {}

  record ConsultSnapshot(
      Long orderId,
      String orderNo,
      String orderStatus,
      String trackingNo,
      String shippingCompany,
      String logisticsLatest,
      String receiverSummary,
      BigDecimal payAmount) {}
}
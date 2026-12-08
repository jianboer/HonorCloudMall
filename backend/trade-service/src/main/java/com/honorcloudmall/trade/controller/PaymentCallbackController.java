package com.honorcloudmall.trade.controller;

import static com.honorcloudmall.common.core.constants.ServiceConstants.HEADER_IDEMPOTENT_KEY;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.service.TradeOrderService;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade/payments")
public class PaymentCallbackController {
  private final TradeOrderService tradeOrderService;

  public PaymentCallbackController(TradeOrderService tradeOrderService) {
    this.tradeOrderService = tradeOrderService;
  }

  /** 模拟支付渠道异步回调（演示幂等）。 */
  @PostMapping("/mock/callback")
  public ApiResponse<Order> mockCallback(
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @RequestBody Map<String, String> body) {
    String orderNo = body.get("orderNo");
    return ApiResponse.ok(tradeOrderService.payByOrderNo(orderNo, idempotentKey));
  }
}
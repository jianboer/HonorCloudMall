package com.honorcloudmall.trade.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.service.TradeOrderService;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade/internal")
public class TradeInternalController {
  private final TradeOrderService tradeOrderService;

  public TradeInternalController(TradeOrderService tradeOrderService) {
    this.tradeOrderService = tradeOrderService;
  }

  @PostMapping("/aftersale-refund")
  public ApiResponse<Void> afterSaleRefund(@RequestBody Map<String, Object> body) {
    String orderNo = String.valueOf(body.get("orderNo"));
    BigDecimal refundAmount = body.get("refundAmount") != null
        ? new BigDecimal(body.get("refundAmount").toString()) : null;
    String refundType = body.get("refundType") != null ? String.valueOf(body.get("refundType")) : "FULL";
    tradeOrderService.processAfterSaleRefund(orderNo, refundAmount, refundType);
    return ApiResponse.ok();
  }
}
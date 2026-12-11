package com.honorcloudmall.trade.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.domain.OrderItem;
import com.honorcloudmall.trade.dto.AftersaleEligibilityDto;
import com.honorcloudmall.trade.dto.OrderConsultSnapshotDto;
import com.honorcloudmall.trade.service.TradeOrderService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade/internal")
public class TradeInternalController {
  private final TradeOrderService tradeOrderService;

  public TradeInternalController(TradeOrderService tradeOrderService) {
    this.tradeOrderService = tradeOrderService;
  }

  @GetMapping("/orders/{orderId}/items")
  public ApiResponse<List<OrderItem>> orderItems(@PathVariable Long orderId) {
    return ApiResponse.ok(tradeOrderService.orderItems(orderId));
  }

  @GetMapping("/orders/{orderId}/consult-snapshot")
  public ApiResponse<OrderConsultSnapshotDto> consultSnapshot(
      @PathVariable Long orderId, @RequestParam Long userId) {
    return ApiResponse.ok(tradeOrderService.consultSnapshot(userId, orderId));
  }

  @PostMapping("/aftersale-eligibility")
  public ApiResponse<AftersaleEligibilityDto> aftersaleEligibility(@RequestBody Map<String, Object> body) {
    Long userId = Long.valueOf(body.get("userId").toString());
    String orderNo = String.valueOf(body.get("orderNo"));
    return ApiResponse.ok(tradeOrderService.checkAftersaleEligibility(userId, orderNo));
  }

  @PostMapping("/purchased-check")
  public ApiResponse<Boolean> purchasedCheck(@RequestBody Map<String, Object> body) {
    Long userId = Long.valueOf(body.get("userId").toString());
    @SuppressWarnings("unchecked")
    List<Object> raw = (List<Object>) body.get("skuIds");
    List<Long> skuIds = raw.stream().map(o -> Long.valueOf(o.toString())).toList();
    return ApiResponse.ok(tradeOrderService.hasPurchasedSkus(userId, skuIds));
  }

  @GetMapping("/users/{userId}/purchased-items")
  public ApiResponse<List<OrderItem>> purchasedItems(
      @PathVariable Long userId, @RequestParam(defaultValue = "30") int limit) {
    return ApiResponse.ok(tradeOrderService.listPurchasedItems(userId, limit));
  }

  @GetMapping("/recommend/order-baskets")
  public ApiResponse<List<List<Long>>> orderBaskets(@RequestParam(defaultValue = "80") int limit) {
    return ApiResponse.ok(tradeOrderService.listPaidOrderBaskets(limit));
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
package com.honorcloudmall.trade.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.domain.CartItem;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.dto.CartAddRequest;
import com.honorcloudmall.trade.dto.CreateOrderRequest;
import com.honorcloudmall.trade.dto.OrderDetailDto;
import com.honorcloudmall.trade.service.TradeOrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade")
public class TradeController {
  private final TradeOrderService tradeOrderService;

  public TradeController(TradeOrderService tradeOrderService) {
    this.tradeOrderService = tradeOrderService;
  }

  @PostMapping("/cart")
  public ApiResponse<Void> addCart(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody CartAddRequest request) {
    tradeOrderService.addCart(userId, request.skuId(), request.quantity());
    return ApiResponse.ok();
  }

  @GetMapping("/cart")
  public ApiResponse<List<CartItem>> cart(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(tradeOrderService.cart(userId));
  }

  @PostMapping("/orders")
  public ApiResponse<OrderDetailDto> create(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody(required = false) CreateOrderRequest request) {
    if (request == null) {
      request = new CreateOrderRequest(null);
    }
    return ApiResponse.ok(tradeOrderService.createFromCart(userId, request));
  }

  @PostMapping("/orders/{orderId}/pay")
  public ApiResponse<Order> pay(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId) {
    return ApiResponse.ok(tradeOrderService.pay(userId, orderId));
  }

  @GetMapping("/orders")
  public ApiResponse<List<Order>> orders(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(tradeOrderService.listOrders(userId));
  }

  @GetMapping("/orders/{orderId}")
  public ApiResponse<OrderDetailDto> detail(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId) {
    return ApiResponse.ok(tradeOrderService.detail(userId, orderId));
  }
}
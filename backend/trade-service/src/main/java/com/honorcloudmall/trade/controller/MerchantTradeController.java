package com.honorcloudmall.trade.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.trade.client.ProductShopClient;
import com.honorcloudmall.trade.client.dto.RemoteShop;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.domain.OrderFulfillment;
import com.honorcloudmall.trade.dto.MerchantStatsDto;
import com.honorcloudmall.trade.dto.ShipOrderRequest;
import com.honorcloudmall.trade.service.TradeOrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/merchant/orders")
@RequireRole({ServiceConstants.ROLE_MERCHANT, ServiceConstants.ROLE_ADMIN})
public class MerchantTradeController {
  private final TradeOrderService tradeOrderService;
  private final ProductShopClient productShopClient;

  public MerchantTradeController(TradeOrderService tradeOrderService, ProductShopClient productShopClient) {
    this.tradeOrderService = tradeOrderService;
    this.productShopClient = productShopClient;
  }

  @GetMapping("/stats")
  public ApiResponse<MerchantStatsDto> stats(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    Long shopId = requireShopId(userId);
    return ApiResponse.ok(tradeOrderService.merchantStats(shopId));
  }

  @GetMapping
  public ApiResponse<PageResult<Order>> list(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size) {
    Long shopId = requireShopId(userId);
    return ApiResponse.ok(tradeOrderService.merchantOrders(shopId, status, page, size));
  }

  @GetMapping("/{orderId}/fulfillments")
  public ApiResponse<List<OrderFulfillment>> fulfillments(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId) {
    Long shopId = requireShopId(userId);
    return ApiResponse.ok(tradeOrderService.merchantFulfillments(shopId, orderId));
  }

  @PostMapping("/{orderId}/ship")
  public ApiResponse<Order> ship(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId,
      @Valid @RequestBody ShipOrderRequest request) {
    Long shopId = requireShopId(userId);
    return ApiResponse.ok(tradeOrderService.merchantShip(shopId, orderId, request));
  }

  private Long requireShopId(Long userId) {
    RemoteShop shop = unwrap(productShopClient.shopByOwner(userId), "店铺信息不可用");
    if (shop == null || shop.getId() == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "尚未绑定店铺");
    }
    return shop.getId();
  }

  private <T> T unwrap(ApiResponse<T> response, String fallback) {
    if (response == null || response.code() != 0) {
      throw new BusinessException(ErrorCodes.INTERNAL, fallback);
    }
    return response.data();
  }
}
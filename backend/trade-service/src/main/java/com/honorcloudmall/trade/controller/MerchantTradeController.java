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
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
  public ApiResponse<MerchantStatsDto> stats(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId) {
    return ApiResponse.ok(tradeOrderService.merchantStats(requireShopId(userId, shopId)));
  }

  @GetMapping(value = "/export", produces = "text/csv;charset=UTF-8")
  public ResponseEntity<byte[]> export(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId,
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "2000") int limit) {
    shopId = requireShopId(userId, shopId);
    String csv = tradeOrderService.merchantOrdersCsv(shopId, status, limit);
    byte[] bom = new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
    byte[] payload = csv.getBytes(StandardCharsets.UTF_8);
    byte[] body = new byte[bom.length + payload.length];
    System.arraycopy(bom, 0, body, 0, bom.length);
    System.arraycopy(payload, 0, body, bom.length, payload.length);
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"merchant-orders.csv\"")
        .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
        .body(body);
  }

  @GetMapping
  public ApiResponse<PageResult<Order>> list(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId,
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size) {
    return ApiResponse.ok(tradeOrderService.merchantOrders(requireShopId(userId, shopId), status, page, size));
  }

  @GetMapping("/{orderId}/fulfillments")
  public ApiResponse<List<OrderFulfillment>> fulfillments(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) Long shopId,
      @PathVariable Long orderId) {
    return ApiResponse.ok(tradeOrderService.merchantFulfillments(requireShopId(userId, shopId), orderId));
  }

  @PostMapping("/{orderId}/ship")
  public ApiResponse<Order> ship(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @RequestParam(required = false) Long shopId,
      @PathVariable Long orderId,
      @Valid @RequestBody ShipOrderRequest request) {
    return ApiResponse.ok(tradeOrderService.merchantShip(requireShopId(userId, shopId), orderId, request, idempotentKey));
  }

  private Long requireShopId(Long userId, Long shopId) {
    RemoteShop shop = unwrap(productShopClient.resolveShop(userId, shopId), "店铺信息不可用");
    if (shop == null || shop.getId() == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "尚未绑定店铺");
    }
    return shop.getId();
  }

  private <T> T unwrap(ApiResponse<T> response, String fallback) {
    if (response == null || response.code() != 0) {
      int code = response != null ? response.code() : ErrorCodes.INTERNAL;
      String msg = response != null && response.message() != null ? response.message() : fallback;
      throw new BusinessException(code, msg);
    }
    return response.data();
  }
}
package com.honorcloudmall.trade.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import static com.honorcloudmall.common.core.constants.ServiceConstants.HEADER_IDEMPOTENT_KEY;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.trade.domain.InvoiceRecord;
import com.honorcloudmall.trade.domain.OrderStatusLog;
import com.honorcloudmall.trade.dto.CartItemDto;
import com.honorcloudmall.trade.dto.InvoiceApplyRequest;
import com.honorcloudmall.trade.dto.InvoiceRecordDto;
import com.honorcloudmall.trade.dto.OrderDto;
import com.honorcloudmall.trade.dto.OrderStatusLogDto;
import com.honorcloudmall.trade.service.CartService;
import com.honorcloudmall.trade.service.InvoiceService;
import com.honorcloudmall.trade.dto.CartAddRequest;
import com.honorcloudmall.trade.dto.CartMergeRequest;
import com.honorcloudmall.trade.dto.CartLineDto;
import com.honorcloudmall.trade.dto.CartUpdateRequest;
import com.honorcloudmall.trade.dto.CreateOrderRequest;
import com.honorcloudmall.trade.dto.DeliveryConflictRequest;
import com.honorcloudmall.trade.dto.DeliveryConflictResult;
import com.honorcloudmall.trade.dto.DirectOrderRequest;
import com.honorcloudmall.trade.dto.DuplicateCheckRequest;
import com.honorcloudmall.trade.dto.DuplicateCheckResult;
import com.honorcloudmall.trade.dto.GroupBuyOrderRequest;
import com.honorcloudmall.trade.dto.FlashOrderRequest;
import com.honorcloudmall.trade.dto.SeckillOrderRequest;
import com.honorcloudmall.trade.dto.LogisticsTraceDto;
import com.honorcloudmall.trade.dto.OrderDetailDto;
import com.honorcloudmall.trade.dto.OrderPreviewDto;
import com.honorcloudmall.trade.dto.SpecSwapInfoDto;
import com.honorcloudmall.trade.dto.SwapSpecRequest;
import com.honorcloudmall.trade.service.TradeOrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade")
public class TradeController {
  private final TradeOrderService tradeOrderService;
  private final InvoiceService invoiceService;
  private final CartService cartService;

  public TradeController(
      TradeOrderService tradeOrderService, InvoiceService invoiceService, CartService cartService) {
    this.tradeOrderService = tradeOrderService;
    this.invoiceService = invoiceService;
    this.cartService = cartService;
  }

  @PostMapping("/cart/merge")
  public ApiResponse<Void> mergeCart(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody CartMergeRequest request) {
    cartService.mergeCart(userId, request.lines());
    return ApiResponse.ok();
  }

  @PostMapping("/cart")
  public ApiResponse<Void> addCart(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody CartAddRequest request) {
    cartService.addCart(userId, request.skuId(), request.quantity());
    return ApiResponse.ok();
  }

  @PutMapping("/cart")
  public ApiResponse<Void> updateCart(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody CartUpdateRequest request) {
    cartService.updateCart(userId, request.skuId(), request.quantity());
    return ApiResponse.ok();
  }

  @DeleteMapping("/cart/{skuId}")
  public ApiResponse<Void> removeCart(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long skuId) {
    cartService.removeCart(userId, skuId);
    return ApiResponse.ok();
  }

  @GetMapping("/cart")
  public ApiResponse<List<CartItemDto>> cart(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(cartService.cart(userId).stream().map(CartItemDto::from).toList());
  }

  @GetMapping("/cart/details")
  public ApiResponse<List<CartLineDto>> cartDetails(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(cartService.cartDetails(userId));
  }

  @GetMapping("/cart/count")
  public ApiResponse<Integer> cartCount(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(cartService.cartCount(userId));
  }

  @PostMapping("/orders/direct")
  public ApiResponse<OrderDetailDto> direct(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @RequestBody DirectOrderRequest request) {
    return ApiResponse.ok(tradeOrderService.createDirect(userId, request, idempotentKey));
  }

  @PostMapping("/orders/group-buy")
  public ApiResponse<OrderDetailDto> groupBuyOrder(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @RequestBody GroupBuyOrderRequest request) {
    return ApiResponse.ok(tradeOrderService.createGroupBuyOrder(userId, request, idempotentKey));
  }

  @PostMapping("/orders/seckill")
  public ApiResponse<OrderDetailDto> seckillOrder(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @Valid @RequestBody SeckillOrderRequest request) {
    return ApiResponse.ok(tradeOrderService.createSeckillOrder(userId, request, idempotentKey));
  }

  @PostMapping("/orders/flash")
  public ApiResponse<OrderDetailDto> flashOrder(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @Valid @RequestBody FlashOrderRequest request) {
    return ApiResponse.ok(tradeOrderService.createFlashOrder(userId, request, idempotentKey));
  }

  @PostMapping("/cart/preview")
  public ApiResponse<OrderPreviewDto> previewCart(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody(required = false) CreateOrderRequest request) {
    return ApiResponse.ok(tradeOrderService.previewOrder(userId, request));
  }

  @PostMapping("/checkout/duplicate-check")
  public ApiResponse<DuplicateCheckResult> duplicateCheck(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody DuplicateCheckRequest request) {
    return ApiResponse.ok(tradeOrderService.checkDuplicateOrders(userId, request));
  }

  @PostMapping("/checkout/delivery-conflicts")
  public ApiResponse<DeliveryConflictResult> deliveryConflicts(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody(required = false) DeliveryConflictRequest request) {
    return ApiResponse.ok(tradeOrderService.checkDeliveryConflicts(userId, request));
  }

  @GetMapping("/orders/{orderId}/items/{itemId}/spec-swap")
  public ApiResponse<SpecSwapInfoDto> specSwapInfo(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId,
      @PathVariable Long itemId) {
    return ApiResponse.ok(tradeOrderService.specSwapInfo(userId, orderId, itemId));
  }

  @PostMapping("/orders/{orderId}/items/{itemId}/spec-swap")
  public ApiResponse<OrderDetailDto> swapSpec(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId,
      @PathVariable Long itemId,
      @Valid @RequestBody SwapSpecRequest request) {
    return ApiResponse.ok(tradeOrderService.swapOrderItemSpec(userId, orderId, itemId, request));
  }

  @PostMapping("/orders")
  public ApiResponse<OrderDetailDto> create(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @RequestBody(required = false) CreateOrderRequest request) {
    return ApiResponse.ok(tradeOrderService.createFromCart(userId, request, idempotentKey));
  }

  @PostMapping("/orders/{orderId}/pay")
  public ApiResponse<OrderDto> pay(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @RequestParam(required = false, defaultValue = "MOCK") String payChannel,
      @PathVariable Long orderId) {
    return ApiResponse.ok(OrderDto.from(tradeOrderService.pay(userId, orderId, idempotentKey, payChannel)));
  }

  @PostMapping("/orders/{orderId}/cancel")
  public ApiResponse<OrderDto> cancel(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId) {
    return ApiResponse.ok(OrderDto.from(tradeOrderService.cancel(userId, orderId)));
  }

  @PostMapping("/orders/{orderId}/confirm")
  public ApiResponse<OrderDto> confirm(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId) {
    return ApiResponse.ok(OrderDto.from(tradeOrderService.confirmReceive(userId, orderId)));
  }

  @GetMapping("/orders")
  public ApiResponse<PageResult<OrderDto>> orders(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String keyword,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size) {
    var pageResult = tradeOrderService.listOrders(userId, status, keyword, page, size);
    PageResult<OrderDto> result = new PageResult<>(
        pageResult.total(), pageResult.records().stream().map(OrderDto::from).toList());
    return ApiResponse.ok(result);
  }

  @GetMapping("/orders/{orderId}")
  public ApiResponse<OrderDetailDto> detail(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId) {
    return ApiResponse.ok(tradeOrderService.detail(userId, orderId));
  }

  @GetMapping("/orders/{orderId}/logistics")
  public ApiResponse<LogisticsTraceDto> logistics(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId) {
    return ApiResponse.ok(tradeOrderService.logistics(userId, orderId));
  }

  @GetMapping("/orders/{orderId}/logs")
  public ApiResponse<List<OrderStatusLogDto>> logs(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long orderId) {
    return ApiResponse.ok(tradeOrderService.statusLogs(userId, orderId).stream()
        .map(OrderStatusLogDto::from).toList());
  }

  @GetMapping("/invoices")
  public ApiResponse<List<InvoiceRecordDto>> invoices(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(invoiceService.listForUser(userId).stream().map(InvoiceRecordDto::from).toList());
  }

  @PostMapping("/invoices")
  public ApiResponse<InvoiceRecordDto> applyInvoice(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody InvoiceApplyRequest request) {
    return ApiResponse.ok(InvoiceRecordDto.from(invoiceService.apply(userId, request)));
  }
}

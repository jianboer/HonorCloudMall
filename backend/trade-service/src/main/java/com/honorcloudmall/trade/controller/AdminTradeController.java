package com.honorcloudmall.trade.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.trade.domain.InvoiceRecord;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.service.InvoiceService;
import com.honorcloudmall.trade.dto.ShipOrderRequest;
import com.honorcloudmall.trade.dto.TradeStatsDto;
import com.honorcloudmall.trade.service.TradeOrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade/admin")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class AdminTradeController {
  private final TradeOrderService tradeOrderService;
  private final InvoiceService invoiceService;

  public AdminTradeController(TradeOrderService tradeOrderService, InvoiceService invoiceService) {
    this.tradeOrderService = tradeOrderService;
    this.invoiceService = invoiceService;
  }

  @GetMapping("/orders")
  public ApiResponse<PageResult<Order>> orders(
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size) {
    return ApiResponse.ok(tradeOrderService.adminList(status, page, size));
  }

  @PostMapping("/orders/{orderId}/ship")
  public ApiResponse<Order> ship(@PathVariable Long orderId, @Valid @RequestBody ShipOrderRequest request) {
    return ApiResponse.ok(tradeOrderService.adminShip(orderId, request));
  }

  @GetMapping("/stats")
  public ApiResponse<TradeStatsDto> stats() {
    return ApiResponse.ok(tradeOrderService.stats());
  }

  @GetMapping("/invoices")
  public ApiResponse<List<InvoiceRecord>> invoices(@RequestParam(required = false) String status) {
    return ApiResponse.ok(invoiceService.listAll(status));
  }

  @PostMapping("/invoices/{invoiceId}/issue")
  public ApiResponse<InvoiceRecord> issueInvoice(@PathVariable Long invoiceId) {
    return ApiResponse.ok(invoiceService.issue(invoiceId));
  }
}
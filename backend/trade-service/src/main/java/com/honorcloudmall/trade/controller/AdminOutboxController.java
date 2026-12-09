package com.honorcloudmall.trade.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.trade.domain.OutboxMessage;
import com.honorcloudmall.trade.service.TradeOrderService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade/admin/outbox")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class AdminOutboxController {
  private final TradeOrderService tradeOrderService;

  public AdminOutboxController(TradeOrderService tradeOrderService) {
    this.tradeOrderService = tradeOrderService;
  }

  @GetMapping
  public ApiResponse<List<OutboxMessage>> list() {
    return ApiResponse.ok(tradeOrderService.listDeadOutbox());
  }

  @PostMapping("/{id}/resend")
  public ApiResponse<Void> resend(@PathVariable Long id) {
    tradeOrderService.resendOutbox(id);
    return ApiResponse.ok();
  }

  @PostMapping("/retry-dead")
  public ApiResponse<Integer> retryAllDead() {
    return ApiResponse.ok(tradeOrderService.retryAllDeadOutbox());
  }
}
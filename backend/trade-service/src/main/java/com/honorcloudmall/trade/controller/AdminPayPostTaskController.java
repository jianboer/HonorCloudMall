package com.honorcloudmall.trade.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.trade.domain.PayPostTask;
import com.honorcloudmall.trade.service.PayPostTaskService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade/admin/pay-post-tasks")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class AdminPayPostTaskController {
  private final PayPostTaskService payPostTaskService;

  public AdminPayPostTaskController(PayPostTaskService payPostTaskService) {
    this.payPostTaskService = payPostTaskService;
  }

  @GetMapping
  public ApiResponse<List<PayPostTask>> list() {
    return ApiResponse.ok(payPostTaskService.listForAdmin());
  }

  @PostMapping("/{id}/retry")
  public ApiResponse<Void> retry(@PathVariable Long id) {
    payPostTaskService.manualRetry(id);
    return ApiResponse.ok();
  }

  @PostMapping("/retry-dead")
  public ApiResponse<Integer> retryAllDead() {
    return ApiResponse.ok(payPostTaskService.retryAllDead());
  }
}
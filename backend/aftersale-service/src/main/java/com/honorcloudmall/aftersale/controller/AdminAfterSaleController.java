package com.honorcloudmall.aftersale.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.aftersale.domain.AfterSaleRequest;
import com.honorcloudmall.aftersale.service.AfterSaleService;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aftersale/admin")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class AdminAfterSaleController {
  private final AfterSaleService afterSaleService;

  public AdminAfterSaleController(AfterSaleService afterSaleService) {
    this.afterSaleService = afterSaleService;
  }

  @GetMapping("/requests")
  public ApiResponse<PageResult<AfterSaleRequest>> list(
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size) {
    return ApiResponse.ok(afterSaleService.adminList(status, page, size));
  }

  @PostMapping("/{id}/approve")
  public ApiResponse<Void> approve(@PathVariable Long id, @RequestParam boolean pass) {
    afterSaleService.approve(id, pass);
    return ApiResponse.ok();
  }

  @PostMapping("/{id}/refund")
  public ApiResponse<Void> refund(@PathVariable Long id, @RequestParam(required = false) BigDecimal amount) {
    afterSaleService.executeRefund(id, amount);
    return ApiResponse.ok();
  }
}
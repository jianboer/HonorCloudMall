package com.honorcloudmall.trade.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.trade.service.PlatformSettingService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trade/settings")
public class PlatformSettingController {
  private final PlatformSettingService platformSettingService;

  public PlatformSettingController(PlatformSettingService platformSettingService) {
    this.platformSettingService = platformSettingService;
  }

  @GetMapping("/return-address")
  public ApiResponse<String> returnAddress() {
    String v = platformSettingService.get("return_address");
    return ApiResponse.ok(v != null ? v : "请联系平台客服获取退货地址");
  }

  @PostMapping("/admin/return-address")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Void> saveReturnAddress(@RequestBody Map<String, String> body) {
    platformSettingService.set("return_address", body.getOrDefault("value", ""));
    return ApiResponse.ok();
  }

  @GetMapping("/order-auto-confirm-days")
  public ApiResponse<Integer> orderAutoConfirmDays() {
    return ApiResponse.ok(platformSettingService.getInt("order_auto_confirm_days", 7));
  }

  @PostMapping("/admin/order-auto-confirm-days")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Void> saveOrderAutoConfirmDays(@RequestBody Map<String, String> body) {
    platformSettingService.set("order_auto_confirm_days", body.getOrDefault("value", "7"));
    return ApiResponse.ok();
  }
}
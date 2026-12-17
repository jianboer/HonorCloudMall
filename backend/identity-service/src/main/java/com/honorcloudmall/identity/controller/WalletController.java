package com.honorcloudmall.identity.controller;

import static com.honorcloudmall.common.core.constants.ServiceConstants.HEADER_IDEMPOTENT_KEY;
import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.identity.domain.UserWallet;
import com.honorcloudmall.identity.service.WalletService;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/wallet")
public class WalletController {
  private final WalletService walletService;

  public WalletController(WalletService walletService) {
    this.walletService = walletService;
  }

  @GetMapping
  public ApiResponse<UserWallet> balance(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(walletService.get(userId));
  }

  @PostMapping("/recharge")
  public ApiResponse<Void> recharge(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @RequestBody Map<String, Object> body) {
    BigDecimal amount = new BigDecimal(body.get("amount").toString());
    walletService.mockRecharge(userId, amount, idempotentKey);
    return ApiResponse.ok();
  }

  @PostMapping("/internal/pay")
  public ApiResponse<Void> internalPay(@RequestBody Map<String, Object> body) {
    Long userId = Long.valueOf(body.get("userId").toString());
    BigDecimal amount = new BigDecimal(body.get("amount").toString());
    String refNo = body.get("refNo") != null ? String.valueOf(body.get("refNo")) : null;
    walletService.pay(userId, amount, refNo);
    return ApiResponse.ok();
  }

  @PostMapping("/internal/refund")
  public ApiResponse<Void> internalRefund(@RequestBody Map<String, Object> body) {
    Long userId = Long.valueOf(body.get("userId").toString());
    BigDecimal amount = new BigDecimal(body.get("amount").toString());
    walletService.refund(userId, amount);
    return ApiResponse.ok();
  }
}
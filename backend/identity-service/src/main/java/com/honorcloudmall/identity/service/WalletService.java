package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.domain.UserWallet;
import java.math.BigDecimal;

public interface WalletService {

  UserWallet get(Long userId);

  void mockRecharge(Long userId, BigDecimal amount, String idempotentKey);

  void pay(Long userId, BigDecimal amount, String refNo);

  void refund(Long userId, BigDecimal amount);
}
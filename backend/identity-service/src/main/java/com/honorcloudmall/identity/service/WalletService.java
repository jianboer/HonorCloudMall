package com.honorcloudmall.identity.service;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.redis.IdempotentService;
import com.honorcloudmall.identity.domain.UserWallet;
import com.honorcloudmall.identity.mapper.UserWalletMapper;
import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface WalletService {
  public UserWallet get(Long userId);
  public void mockRecharge(Long userId, BigDecimal amount, String idempotentKey);
  public void pay(Long userId, BigDecimal amount, String refNo);
  public void refund(Long userId, BigDecimal amount);
}

package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.identity.service.*;

import com.honorcloudmall.identity.service.WalletService;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.redis.IdempotentService;
import com.honorcloudmall.identity.domain.UserWallet;
import com.honorcloudmall.identity.mapper.UserWalletMapper;
import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletServiceImpl implements WalletService {
  private final UserWalletMapper walletMapper;
  private final IdempotentService idempotentService;

  public WalletServiceImpl(UserWalletMapper walletMapper, IdempotentService idempotentService) {
    this.walletMapper = walletMapper;
    this.idempotentService = idempotentService;
  }

  public UserWallet get(Long userId) {
    UserWallet w = walletMapper.selectById(userId);
    if (w == null) {
      w = new UserWallet();
      w.setUserId(userId);
      w.setBalance(BigDecimal.ZERO);
      walletMapper.insert(w);
    }
    return w;
  }

  @Transactional
  public void mockRecharge(Long userId, BigDecimal amount, String idempotentKey) {
    if (idempotentKey != null && !idempotentKey.isBlank()) {
      if (!idempotentService.accept("wallet:recharge:" + userId, idempotentKey, Duration.ofHours(24))) {
        throw new BusinessException(ErrorCodes.CONFLICT, "充值请求重复");
      }
    }
    if (amount == null || amount.signum() <= 0) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "充值金额无效");
    }
    UserWallet w = get(userId);
    w.setBalance(w.getBalance().add(amount));
    walletMapper.updateById(w);
  }

  @Transactional
  public void pay(Long userId, BigDecimal amount, String refNo) {
    if (amount == null || amount.signum() <= 0) {
      return;
    }
    UserWallet w = get(userId);
    if (w.getBalance().compareTo(amount) < 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "余额不足");
    }
    w.setBalance(w.getBalance().subtract(amount));
    walletMapper.updateById(w);
  }

  @Transactional
  public void refund(Long userId, BigDecimal amount) {
    if (amount == null || amount.signum() <= 0) {
      return;
    }
    UserWallet w = get(userId);
    w.setBalance(w.getBalance().add(amount));
    walletMapper.updateById(w);
  }
}
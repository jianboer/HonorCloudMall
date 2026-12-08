package com.honorcloudmall.identity.service;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.UserWallet;
import com.honorcloudmall.identity.mapper.UserWalletMapper;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {
  private final UserWalletMapper walletMapper;

  public WalletService(UserWalletMapper walletMapper) {
    this.walletMapper = walletMapper;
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
  public void mockRecharge(Long userId, BigDecimal amount) {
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
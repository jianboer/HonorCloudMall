package com.honorcloudmall.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.domain.MemberPoints;
import com.honorcloudmall.identity.domain.PointsLedger;
import com.honorcloudmall.identity.mapper.MemberPointsMapper;
import com.honorcloudmall.identity.mapper.PointsLedgerMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PointsService {
  private final MemberPointsMapper pointsMapper;
  private final PointsLedgerMapper ledgerMapper;

  public PointsService(MemberPointsMapper pointsMapper, PointsLedgerMapper ledgerMapper) {
    this.pointsMapper = pointsMapper;
    this.ledgerMapper = ledgerMapper;
  }

  public MemberPoints balance(Long userId) {
    MemberPoints mp = pointsMapper.selectById(userId);
    if (mp == null) {
      mp = new MemberPoints();
      mp.setUserId(userId);
      mp.setBalance(0);
      mp.setTier("NORMAL");
      mp.setEarnRate(BigDecimal.ONE);
      pointsMapper.insert(mp);
    }
    if (mp.getEarnRate() == null) {
      mp.setEarnRate(BigDecimal.ONE);
    }
    if (mp.getTier() == null) {
      mp.setTier("NORMAL");
    }
    return mp;
  }

  public BigDecimal earnRate(Long userId) {
    return balance(userId).getEarnRate();
  }

  public List<PointsLedger> ledger(Long userId) {
    return ledgerMapper.selectList(new LambdaQueryWrapper<PointsLedger>()
        .eq(PointsLedger::getUserId, userId).orderByDesc(PointsLedger::getId));
  }

  @Transactional
  public void spend(Long userId, int delta, String reason, String refNo) {
    if (delta <= 0) {
      return;
    }
    MemberPoints mp = balance(userId);
    if (mp.getBalance() < delta) {
      throw new com.honorcloudmall.common.core.exception.BusinessException(
          com.honorcloudmall.common.core.exception.ErrorCodes.CONFLICT, "积分不足");
    }
    mp.setBalance(mp.getBalance() - delta);
    pointsMapper.updateById(mp);
    PointsLedger row = new PointsLedger();
    row.setUserId(userId);
    row.setDelta(-delta);
    row.setReason(reason);
    row.setRefNo(refNo);
    ledgerMapper.insert(row);
  }

  @Transactional
  public void earn(Long userId, int delta, String reason, String refNo) {
    if (delta <= 0) {
      return;
    }
    MemberPoints mp = balance(userId);
    BigDecimal rate = mp.getEarnRate() != null ? mp.getEarnRate() : BigDecimal.ONE;
    int credited = BigDecimal.valueOf(delta).multiply(rate).setScale(0, RoundingMode.DOWN).intValue();
    if (credited <= 0) {
      return;
    }
    mp.setBalance(mp.getBalance() + credited);
    refreshTier(mp);
    pointsMapper.updateById(mp);
    PointsLedger row = new PointsLedger();
    row.setUserId(userId);
    row.setDelta(credited);
    row.setReason(reason);
    row.setRefNo(refNo);
    ledgerMapper.insert(row);
  }

  private void refreshTier(MemberPoints mp) {
    int bal = mp.getBalance();
    if (bal >= 10000) {
      mp.setTier("GOLD");
      mp.setEarnRate(new BigDecimal("1.50"));
    } else if (bal >= 3000) {
      mp.setTier("SILVER");
      mp.setEarnRate(new BigDecimal("1.20"));
    } else {
      mp.setTier("NORMAL");
      mp.setEarnRate(BigDecimal.ONE);
    }
  }
}
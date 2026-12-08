package com.honorcloudmall.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.domain.MemberPoints;
import com.honorcloudmall.identity.domain.PointsLedger;
import com.honorcloudmall.identity.mapper.MemberPointsMapper;
import com.honorcloudmall.identity.mapper.PointsLedgerMapper;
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
      pointsMapper.insert(mp);
    }
    return mp;
  }

  public List<PointsLedger> ledger(Long userId) {
    return ledgerMapper.selectList(new LambdaQueryWrapper<PointsLedger>()
        .eq(PointsLedger::getUserId, userId).orderByDesc(PointsLedger::getId));
  }

  @Transactional
  public void earn(Long userId, int delta, String reason, String refNo) {
    if (delta <= 0) {
      return;
    }
    MemberPoints mp = balance(userId);
    mp.setBalance(mp.getBalance() + delta);
    pointsMapper.updateById(mp);
    PointsLedger row = new PointsLedger();
    row.setUserId(userId);
    row.setDelta(delta);
    row.setReason(reason);
    row.setRefNo(refNo);
    ledgerMapper.insert(row);
  }
}
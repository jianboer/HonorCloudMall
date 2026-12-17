package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.identity.service.*;

import com.honorcloudmall.identity.service.PointsService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.domain.MemberPoints;
import com.honorcloudmall.identity.domain.PointsLedger;
import com.honorcloudmall.identity.dto.TierPlanDto;
import com.honorcloudmall.identity.mapper.MemberPointsMapper;
import com.honorcloudmall.identity.mapper.PointsLedgerMapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.redis.IdempotentService;
import java.math.BigDecimal;
import java.time.Duration;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PointsServiceImpl implements PointsService {
  private final MemberPointsMapper pointsMapper;
  private final PointsLedgerMapper ledgerMapper;
  private final WalletService walletService;
  private final IdempotentService idempotentService;

  public PointsServiceImpl(
      MemberPointsMapper pointsMapper,
      PointsLedgerMapper ledgerMapper,
      WalletService walletService,
      IdempotentService idempotentService) {
    this.pointsMapper = pointsMapper;
    this.ledgerMapper = ledgerMapper;
    this.walletService = walletService;
    this.idempotentService = idempotentService;
  }

  public List<TierPlanDto> tierPlans() {
    return List.of(
        new TierPlanDto("SILVER", "银卡会员", new BigDecimal("1.20"), 500, new BigDecimal("29.00"), "积分获取+20%"),
        new TierPlanDto("GOLD", "金卡会员", new BigDecimal("1.50"), 2000, new BigDecimal("99.00"), "积分获取+50%"));
  }

  public MemberPoints balance(Long userId) {
    MemberPoints mp = pointsMapper.selectById(userId);
    if (mp == null) {
      mp = new MemberPoints();
      mp.setUserId(userId);
      mp.setBalance(0);
      mp.setTier("NORMAL");
      mp.setEarnRate(BigDecimal.ONE);
      mp.setTierLocked(0);
      pointsMapper.insert(mp);
    }
    if (mp.getTierLocked() == null) {
      mp.setTierLocked(0);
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
    if (mp.getTierLocked() == null || mp.getTierLocked() == 0) {
      refreshTier(mp);
    }
    pointsMapper.updateById(mp);
    PointsLedger row = new PointsLedger();
    row.setUserId(userId);
    row.setDelta(credited);
    row.setReason(reason);
    row.setRefNo(refNo);
    ledgerMapper.insert(row);
  }

  @Transactional
  public MemberPoints upgradeTier(Long userId, String tier, String payType, String idempotentKey) {
    if (idempotentKey == null || idempotentKey.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "缺少幂等键 X-Idempotent-Key");
    }
    if (!idempotentService.accept("points:tier:" + userId, idempotentKey, Duration.ofHours(24))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "会员购买请求重复，请勿连续点击");
    }
    String t = tier != null ? tier.toUpperCase() : "";
    TierPlanDto plan = tierPlans().stream().filter(p -> p.tier().equals(t)).findFirst().orElse(null);
    if (plan == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "会员等级无效");
    }
    MemberPoints mp = balance(userId);
    if (tierRank(mp.getTier()) >= tierRank(plan.tier())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "当前会员等级已不低于所选套餐");
    }
    int pointsCost = effectivePointsCost(mp, plan);
    BigDecimal walletCost = effectiveWalletCost(mp, plan);
    String pay = payType != null ? payType.toUpperCase() : "POINTS";
    String reason = tierRank(mp.getTier()) > 0 ? "升级至" + plan.title() : "购买" + plan.title();
    if ("WALLET".equals(pay)) {
      var wallet = walletService.get(userId);
      if (wallet.getBalance().compareTo(walletCost) < 0) {
        throw new BusinessException(ErrorCodes.CONFLICT, "余额不足，无法购买该会员");
      }
      walletService.pay(userId, walletCost, "TIER-" + t);
    } else {
      if (mp.getBalance() < pointsCost) {
        throw new BusinessException(ErrorCodes.CONFLICT, "积分不足，无法升级该会员");
      }
      spend(userId, pointsCost, reason, "TIER-" + t);
    }
    mp = balance(userId);
    mp.setTier(plan.tier());
    mp.setEarnRate(plan.earnRate());
    mp.setTierLocked(1);
    pointsMapper.updateById(mp);
    return mp;
  }

  private static int tierRank(String tier) {
    if (tier == null) {
      return 0;
    }
    return switch (tier.toUpperCase()) {
      case "GOLD" -> 2;
      case "SILVER" -> 1;
      default -> 0;
    };
  }

  private int effectivePointsCost(MemberPoints mp, TierPlanDto target) {
    if (isPaidSilverToGold(mp, target)) {
      TierPlanDto silver = planByTier("SILVER");
      return Math.max(0, target.pointsCost() - silver.pointsCost());
    }
    return target.pointsCost();
  }

  private BigDecimal effectiveWalletCost(MemberPoints mp, TierPlanDto target) {
    if (isPaidSilverToGold(mp, target)) {
      TierPlanDto silver = planByTier("SILVER");
      BigDecimal diff = target.walletCost().subtract(silver.walletCost());
      return diff.signum() < 0 ? BigDecimal.ZERO : diff;
    }
    return target.walletCost();
  }

  private boolean isPaidSilverToGold(MemberPoints mp, TierPlanDto target) {
    return mp.getTierLocked() != null
        && mp.getTierLocked() == 1
        && "SILVER".equalsIgnoreCase(mp.getTier())
        && "GOLD".equalsIgnoreCase(target.tier());
  }

  private TierPlanDto planByTier(String tier) {
    return tierPlans().stream()
        .filter(p -> p.tier().equalsIgnoreCase(tier))
        .findFirst()
        .orElseThrow(() -> new BusinessException(ErrorCodes.INTERNAL, "会员套餐配置缺失"));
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
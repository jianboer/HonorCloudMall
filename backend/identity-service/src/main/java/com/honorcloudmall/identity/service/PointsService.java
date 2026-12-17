package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.domain.MemberPoints;
import com.honorcloudmall.identity.domain.PointsLedger;
import com.honorcloudmall.identity.dto.TierPlanDto;
import java.math.BigDecimal;
import java.util.List;

public interface PointsService {

  List<TierPlanDto> tierPlans();

  MemberPoints balance(Long userId);

  BigDecimal earnRate(Long userId);

  List<PointsLedger> ledger(Long userId);

  void spend(Long userId, int delta, String reason, String refNo);

  void earn(Long userId, int delta, String reason, String refNo);

  MemberPoints upgradeTier(Long userId, String tier, String payType, String idempotentKey);
}
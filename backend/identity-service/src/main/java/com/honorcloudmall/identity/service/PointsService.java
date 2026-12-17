package com.honorcloudmall.identity.service;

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

public interface PointsService {
  public List<TierPlanDto> tierPlans();
  public MemberPoints balance(Long userId);
  public BigDecimal earnRate(Long userId);
  public List<PointsLedger> ledger(Long userId);
  public void spend(Long userId, int delta, String reason, String refNo);
  public void earn(Long userId, int delta, String reason, String refNo);
  public MemberPoints upgradeTier(Long userId, String tier, String payType, String idempotentKey);
}

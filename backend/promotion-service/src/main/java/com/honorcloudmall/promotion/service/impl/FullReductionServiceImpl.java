package com.honorcloudmall.promotion.service.impl;

import com.honorcloudmall.promotion.domain.FullReductionRule;
import com.honorcloudmall.promotion.mapper.FullReductionRuleMapper;
import com.honorcloudmall.promotion.service.FullReductionService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FullReductionServiceImpl implements FullReductionService {
  private final FullReductionRuleMapper ruleMapper;

  public FullReductionServiceImpl(FullReductionRuleMapper ruleMapper) {
    this.ruleMapper = ruleMapper;
  }

  @Override
  public List<FullReductionRule> listActive() {
    return ruleMapper.selectActive();
  }

  @Override
  public BigDecimal apply(BigDecimal orderAmount) {
    if (orderAmount == null) {
      return BigDecimal.ZERO;
    }
    BigDecimal best = BigDecimal.ZERO;
    for (FullReductionRule rule : listActive()) {
      if (orderAmount.compareTo(rule.getMinAmount()) >= 0
          && rule.getReductionAmount().compareTo(best) > 0) {
        best = rule.getReductionAmount();
      }
    }
    return best;
  }

  @Override
  public Long save(FullReductionRule rule) {
    rule.setStatus(1);
    ruleMapper.insert(rule);
    return rule.getId();
  }
}
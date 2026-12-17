package com.honorcloudmall.promotion.service.impl;

import com.honorcloudmall.promotion.service.*;

import com.honorcloudmall.promotion.service.FullReductionService;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.promotion.domain.FullReductionRule;
import com.honorcloudmall.promotion.mapper.FullReductionRuleMapper;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FullReductionServiceImpl implements FullReductionService {
  private final FullReductionRuleMapper ruleMapper;

  public FullReductionServiceImpl(FullReductionRuleMapper ruleMapper) {
    this.ruleMapper = ruleMapper;
  }

  public List<FullReductionRule> listActive() {
    return ruleMapper.selectList(new LambdaQueryWrapper<FullReductionRule>().eq(FullReductionRule::getStatus, 1));
  }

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
}
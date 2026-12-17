package com.honorcloudmall.promotion.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.promotion.domain.FullReductionRule;
import com.honorcloudmall.promotion.mapper.FullReductionRuleMapper;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

public interface FullReductionService {
  public List<FullReductionRule> listActive();
  public BigDecimal apply(BigDecimal orderAmount);
}

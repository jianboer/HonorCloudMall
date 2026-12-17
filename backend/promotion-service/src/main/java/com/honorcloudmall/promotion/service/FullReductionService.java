package com.honorcloudmall.promotion.service;

import com.honorcloudmall.promotion.domain.FullReductionRule;
import java.math.BigDecimal;
import java.util.List;

public interface FullReductionService {

  List<FullReductionRule> listActive();

  BigDecimal apply(BigDecimal orderAmount);

  Long save(FullReductionRule rule);
}
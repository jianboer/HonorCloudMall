package com.honorcloudmall.promotion.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.promotion.domain.FullReductionRule;
import com.honorcloudmall.promotion.mapper.FullReductionRuleMapper;
import com.honorcloudmall.promotion.service.FullReductionService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/full-reduction")
public class FullReductionController {
  private final FullReductionService fullReductionService;
  private final FullReductionRuleMapper ruleMapper;

  public FullReductionController(FullReductionService fullReductionService, FullReductionRuleMapper ruleMapper) {
    this.fullReductionService = fullReductionService;
    this.ruleMapper = ruleMapper;
  }

  @GetMapping("/rules")
  public ApiResponse<List<FullReductionRule>> rules() {
    return ApiResponse.ok(fullReductionService.listActive());
  }

  @PostMapping("/internal/apply")
  public ApiResponse<BigDecimal> apply(@RequestBody Map<String, Object> body) {
    BigDecimal amount = new BigDecimal(body.get("orderAmount").toString());
    return ApiResponse.ok(fullReductionService.apply(amount));
  }

  @PostMapping("/admin/save")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Long> save(@RequestBody FullReductionRule rule) {
    rule.setStatus(1);
    ruleMapper.insert(rule);
    return ApiResponse.ok(rule.getId());
  }
}
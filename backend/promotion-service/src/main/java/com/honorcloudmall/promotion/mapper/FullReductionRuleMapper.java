package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.FullReductionRule;

@org.apache.ibatis.annotations.Mapper
public interface FullReductionRuleMapper extends BaseMapper<FullReductionRule> {
  FullReductionRule selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.FullReductionRule;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface FullReductionRuleMapper extends BaseMapper<FullReductionRule> {

  List<FullReductionRule> selectActive();

  long countByTitle(@Param("title") String title);
}
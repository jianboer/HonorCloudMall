package com.honorcloudmall.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.MerchantAgentSkill;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface MerchantAgentSkillMapper extends BaseMapper<MerchantAgentSkill> {

  List<MerchantAgentSkill> selectByUserIdOrderBySort(@Param("userId") Long userId);

  MerchantAgentSkill selectByUserIdAndSkillCode(@Param("userId") Long userId, @Param("skillCode") String skillCode);

  int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

  List<MerchantAgentSkill> selectEnabledByUserIdOrderBySort(@Param("userId") Long userId);
}

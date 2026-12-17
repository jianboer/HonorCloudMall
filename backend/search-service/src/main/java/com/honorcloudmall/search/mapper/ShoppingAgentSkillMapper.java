package com.honorcloudmall.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.ShoppingAgentSkill;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface ShoppingAgentSkillMapper extends BaseMapper<ShoppingAgentSkill> {

  List<ShoppingAgentSkill> selectByUserIdOrderBySort(@Param("userId") Long userId);

  ShoppingAgentSkill selectByUserIdAndSkillCode(@Param("userId") Long userId, @Param("skillCode") String skillCode);

  int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

  List<ShoppingAgentSkill> selectEnabledByUserIdOrderBySort(@Param("userId") Long userId);
}

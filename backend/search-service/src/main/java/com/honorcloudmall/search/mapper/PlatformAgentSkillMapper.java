package com.honorcloudmall.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.PlatformAgentSkill;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface PlatformAgentSkillMapper extends BaseMapper<PlatformAgentSkill> {

  List<PlatformAgentSkill> selectByUserIdOrderBySort(@Param("userId") Long userId);

  PlatformAgentSkill selectByUserIdAndSkillCode(@Param("userId") Long userId, @Param("skillCode") String skillCode);

  int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

  List<PlatformAgentSkill> selectEnabledByUserIdOrderBySort(@Param("userId") Long userId);
}

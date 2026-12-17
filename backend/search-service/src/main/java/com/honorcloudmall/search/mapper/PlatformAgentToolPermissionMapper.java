package com.honorcloudmall.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.PlatformAgentToolPermission;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface PlatformAgentToolPermissionMapper extends BaseMapper<PlatformAgentToolPermission> {

  PlatformAgentToolPermission selectByUserIdAndToolName(@Param("userId") Long userId, @Param("toolName") String toolName);

  int updateEnabledByUserIdAndToolName(@Param("userId") Long userId, @Param("toolName") String toolName, @Param("enabled") Integer enabled);

  List<PlatformAgentToolPermission> selectByUserId(@Param("userId") Long userId);
}

package com.honorcloudmall.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.ShoppingAgentToolPermission;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface ShoppingAgentToolPermissionMapper extends BaseMapper<ShoppingAgentToolPermission> {

  ShoppingAgentToolPermission selectByUserIdAndToolName(@Param("userId") Long userId, @Param("toolName") String toolName);

  int updateEnabledByUserIdAndToolName(@Param("userId") Long userId, @Param("toolName") String toolName, @Param("enabled") Integer enabled);

  List<ShoppingAgentToolPermission> selectByUserId(@Param("userId") Long userId);
}

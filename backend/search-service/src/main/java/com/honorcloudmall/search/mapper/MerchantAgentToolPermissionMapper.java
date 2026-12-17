package com.honorcloudmall.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.MerchantAgentToolPermission;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface MerchantAgentToolPermissionMapper extends BaseMapper<MerchantAgentToolPermission> {

  MerchantAgentToolPermission selectByUserIdAndToolName(@Param("userId") Long userId, @Param("toolName") String toolName);

  int updateEnabledByUserIdAndToolName(@Param("userId") Long userId, @Param("toolName") String toolName, @Param("enabled") Integer enabled);

  List<MerchantAgentToolPermission> selectByUserId(@Param("userId") Long userId);
}

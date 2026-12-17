package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.SysRoleMenu;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {

  List<SysRoleMenu> selectByRoleId(@Param("roleId") Long roleId);

  int deleteByRoleId(@Param("roleId") Long roleId);
}

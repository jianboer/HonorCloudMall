package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.SysRoleMenu;

@org.apache.ibatis.annotations.Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {
  SysRoleMenu selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
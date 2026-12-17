package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.SysRole;

@org.apache.ibatis.annotations.Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
  SysRole selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
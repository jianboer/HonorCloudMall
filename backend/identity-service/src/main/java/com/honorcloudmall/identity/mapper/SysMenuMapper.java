package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.SysMenu;

@org.apache.ibatis.annotations.Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {
  SysMenu selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
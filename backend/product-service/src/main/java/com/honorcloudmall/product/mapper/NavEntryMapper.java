package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.NavEntry;

@org.apache.ibatis.annotations.Mapper
public interface NavEntryMapper extends BaseMapper<NavEntry> {
  NavEntry selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
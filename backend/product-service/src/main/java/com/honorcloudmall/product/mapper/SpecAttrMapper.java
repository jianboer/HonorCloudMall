package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.SpecAttr;

@org.apache.ibatis.annotations.Mapper
public interface SpecAttrMapper extends BaseMapper<SpecAttr> {
  SpecAttr selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.SpecAttrValue;

@org.apache.ibatis.annotations.Mapper
public interface SpecAttrValueMapper extends BaseMapper<SpecAttrValue> {
  SpecAttrValue selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
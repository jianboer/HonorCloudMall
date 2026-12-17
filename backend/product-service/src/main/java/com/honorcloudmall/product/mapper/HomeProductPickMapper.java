package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.HomeProductPick;

@org.apache.ibatis.annotations.Mapper
public interface HomeProductPickMapper extends BaseMapper<HomeProductPick> {
  HomeProductPick selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.HomeBrandPick;

@org.apache.ibatis.annotations.Mapper
public interface HomeBrandPickMapper extends BaseMapper<HomeBrandPick> {
  HomeBrandPick selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
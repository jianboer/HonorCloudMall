package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Sku;

@org.apache.ibatis.annotations.Mapper
public interface SkuMapper extends BaseMapper<Sku> {
  Sku selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
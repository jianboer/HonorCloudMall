package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.ProductFootprint;

@org.apache.ibatis.annotations.Mapper
public interface ProductFootprintMapper extends BaseMapper<ProductFootprint> {
  ProductFootprint selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
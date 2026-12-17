package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Brand;

@org.apache.ibatis.annotations.Mapper
public interface BrandMapper extends BaseMapper<Brand> {
  Brand selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
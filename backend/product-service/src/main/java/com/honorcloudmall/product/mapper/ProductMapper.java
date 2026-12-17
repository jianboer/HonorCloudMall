package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Product;

@org.apache.ibatis.annotations.Mapper
public interface ProductMapper extends BaseMapper<Product> {
  Product selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
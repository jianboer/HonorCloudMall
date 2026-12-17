package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Category;

@org.apache.ibatis.annotations.Mapper
public interface CategoryMapper extends BaseMapper<Category> {
  Category selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
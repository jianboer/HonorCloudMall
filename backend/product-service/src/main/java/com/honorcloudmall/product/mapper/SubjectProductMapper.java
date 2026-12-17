package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.SubjectProduct;

@org.apache.ibatis.annotations.Mapper
public interface SubjectProductMapper extends BaseMapper<SubjectProduct> {
  SubjectProduct selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
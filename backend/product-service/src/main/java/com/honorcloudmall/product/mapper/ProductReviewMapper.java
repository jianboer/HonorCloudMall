package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.ProductReview;

@org.apache.ibatis.annotations.Mapper
public interface ProductReviewMapper extends BaseMapper<ProductReview> {
  ProductReview selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
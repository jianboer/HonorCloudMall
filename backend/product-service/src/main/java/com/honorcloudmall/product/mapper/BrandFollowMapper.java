package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.BrandFollow;

@org.apache.ibatis.annotations.Mapper
public interface BrandFollowMapper extends BaseMapper<BrandFollow> {
  BrandFollow selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
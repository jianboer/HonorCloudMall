package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Shop;

@org.apache.ibatis.annotations.Mapper
public interface ShopMapper extends BaseMapper<Shop> {
  Shop selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
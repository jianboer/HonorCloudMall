package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.ShopFollow;

@org.apache.ibatis.annotations.Mapper
public interface ShopFollowMapper extends BaseMapper<ShopFollow> {
  ShopFollow selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
package com.honorcloudmall.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.inventory.domain.SkuStock;

@org.apache.ibatis.annotations.Mapper
public interface SkuStockMapper extends BaseMapper<SkuStock> {
  SkuStock selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
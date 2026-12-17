package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.SeckillActivity;

@org.apache.ibatis.annotations.Mapper
public interface SeckillActivityMapper extends BaseMapper<SeckillActivity> {
  SeckillActivity selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
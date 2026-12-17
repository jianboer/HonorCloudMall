package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.PointsRedeemItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PointsRedeemItemMapper extends BaseMapper<PointsRedeemItem> {
  PointsRedeemItem selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
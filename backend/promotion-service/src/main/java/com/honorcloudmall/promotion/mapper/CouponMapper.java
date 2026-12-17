package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.Coupon;

@org.apache.ibatis.annotations.Mapper
public interface CouponMapper extends BaseMapper<Coupon> {
  Coupon selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
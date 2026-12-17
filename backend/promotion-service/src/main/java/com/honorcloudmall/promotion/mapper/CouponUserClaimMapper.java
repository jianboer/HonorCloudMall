package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.CouponUserClaim;

@org.apache.ibatis.annotations.Mapper
public interface CouponUserClaimMapper extends BaseMapper<CouponUserClaim> {
  CouponUserClaim selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
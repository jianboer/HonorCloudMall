package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.CouponUserClaim;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CouponUserClaimMapper extends BaseMapper<CouponUserClaim> {

  List<CouponUserClaim> selectByUserId(@Param("userId") Long userId);

  List<CouponUserClaim> selectByUserIdOrderByIdDesc(@Param("userId") Long userId);

  CouponUserClaim selectByUserIdAndCouponCode(
      @Param("userId") Long userId, @Param("couponCode") String couponCode);

  long countByUserIdAndCouponCode(
      @Param("userId") Long userId, @Param("couponCode") String couponCode);
}
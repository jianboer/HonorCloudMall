package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.Coupon;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CouponMapper extends BaseMapper<Coupon> {

  long countByCode(@Param("code") String code);

  List<Coupon> selectActive(@Param("now") LocalDateTime now);

  List<Coupon> selectByCodes(@Param("codes") List<String> codes);

  Coupon selectByCode(@Param("code") String code);

  List<Coupon> selectExpiredActive(@Param("now") LocalDateTime now, @Param("limit") int limit);
}
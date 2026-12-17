package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.CartItem;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CartItemMapper extends BaseMapper<CartItem> {

  CartItem selectByUserIdAndSkuId(@Param("userId") Long userId, @Param("skuId") Long skuId);

  int deleteByUserIdAndSkuId(@Param("userId") Long userId, @Param("skuId") Long skuId);

  List<CartItem> selectByUserId(@Param("userId") Long userId);

  int deleteByUserId(@Param("userId") Long userId);

  int deleteByUserIdAndSkuIds(@Param("userId") Long userId, @Param("skuIds") List<Long> skuIds);
}
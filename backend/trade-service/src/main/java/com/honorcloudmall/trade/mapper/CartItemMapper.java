package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.CartItem;

@org.apache.ibatis.annotations.Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {
  CartItem selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
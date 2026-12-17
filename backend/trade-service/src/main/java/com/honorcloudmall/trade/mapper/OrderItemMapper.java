package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.OrderItem;

@org.apache.ibatis.annotations.Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
  OrderItem selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
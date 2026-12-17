package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.OrderStatusLog;

@org.apache.ibatis.annotations.Mapper
public interface OrderStatusLogMapper extends BaseMapper<OrderStatusLog> {
  OrderStatusLog selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
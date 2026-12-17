package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.OrderFulfillment;

@org.apache.ibatis.annotations.Mapper
public interface OrderFulfillmentMapper extends BaseMapper<OrderFulfillment> {
  OrderFulfillment selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
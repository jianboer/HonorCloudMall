package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.Order;

@org.apache.ibatis.annotations.Mapper
public interface OrderMapper extends BaseMapper<Order> {
  Order selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
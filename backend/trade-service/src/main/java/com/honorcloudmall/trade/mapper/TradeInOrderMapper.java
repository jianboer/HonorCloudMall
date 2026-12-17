package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.TradeInOrder;
import org.apache.ibatis.annotations.Param;

public interface TradeInOrderMapper extends BaseMapper<TradeInOrder> {

  long countByOrderId(@Param("orderId") Long orderId);
}
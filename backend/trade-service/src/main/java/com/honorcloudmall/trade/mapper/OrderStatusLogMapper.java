package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.OrderStatusLog;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OrderStatusLogMapper extends BaseMapper<OrderStatusLog> {

  List<OrderStatusLog> selectByOrderIdAsc(@Param("orderId") Long orderId);
}
package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.OrderFulfillment;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OrderFulfillmentMapper extends BaseMapper<OrderFulfillment> {

  List<OrderFulfillment> selectByOrderId(@Param("orderId") Long orderId);

  OrderFulfillment selectByOrderIdAndShopId(@Param("orderId") Long orderId, @Param("shopId") Long shopId);

  List<OrderFulfillment> selectByOrderIdAndShopIdList(
      @Param("orderId") Long orderId, @Param("shopId") Long shopId);
}
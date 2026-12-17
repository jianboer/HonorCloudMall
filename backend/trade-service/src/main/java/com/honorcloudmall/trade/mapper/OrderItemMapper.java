package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.OrderItem;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OrderItemMapper extends BaseMapper<OrderItem> {

  List<Long> selectDistinctOrderIdsByShopId(@Param("shopId") Long shopId);

  List<OrderItem> selectByShopId(@Param("shopId") Long shopId);

  List<OrderItem> selectByOrderId(@Param("orderId") Long orderId);

  List<OrderItem> selectByOrderIds(@Param("orderIds") Collection<Long> orderIds);

  List<OrderItem> selectBySkuIds(@Param("skuIds") Collection<Long> skuIds);
}
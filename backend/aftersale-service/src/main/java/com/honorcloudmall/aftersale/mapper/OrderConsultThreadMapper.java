package com.honorcloudmall.aftersale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.honorcloudmall.aftersale.domain.OrderConsultThread;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OrderConsultThreadMapper extends BaseMapper<OrderConsultThread> {

  OrderConsultThread selectByOrderIdAndUserId(
      @Param("orderId") Long orderId, @Param("userId") Long userId);

  List<OrderConsultThread> selectByUserIdOrderByLastMessageAtDesc(@Param("userId") Long userId);

  IPage<OrderConsultThread> selectAdminPage(IPage<OrderConsultThread> page, @Param("status") String status);
}
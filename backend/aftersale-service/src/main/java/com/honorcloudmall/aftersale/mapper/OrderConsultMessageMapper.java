package com.honorcloudmall.aftersale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.aftersale.domain.OrderConsultMessage;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OrderConsultMessageMapper extends BaseMapper<OrderConsultMessage> {

  List<OrderConsultMessage> selectByThreadIdOrderByIdAsc(@Param("threadId") Long threadId);

  OrderConsultMessage selectLastByThreadId(@Param("threadId") Long threadId);
}
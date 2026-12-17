package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.PaymentRecord;
import org.apache.ibatis.annotations.Param;

public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {

  PaymentRecord selectLatestByOrderNo(@Param("orderNo") String orderNo);
}
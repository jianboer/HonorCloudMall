package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.PaymentRecord;

@org.apache.ibatis.annotations.Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
  PaymentRecord selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
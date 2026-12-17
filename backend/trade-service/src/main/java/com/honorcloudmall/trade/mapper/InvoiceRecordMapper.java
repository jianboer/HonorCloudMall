package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.InvoiceRecord;

@org.apache.ibatis.annotations.Mapper
public interface InvoiceRecordMapper extends BaseMapper<InvoiceRecord> {
  InvoiceRecord selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
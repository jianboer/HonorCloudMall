package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.OutboxMessage;

@org.apache.ibatis.annotations.Mapper
public interface OutboxMessageMapper extends BaseMapper<OutboxMessage> {
  OutboxMessage selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
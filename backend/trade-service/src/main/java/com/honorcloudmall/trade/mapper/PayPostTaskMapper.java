package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.trade.domain.PayPostTask;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PayPostTaskMapper extends BaseMapper<PayPostTask> {
  PayPostTask selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
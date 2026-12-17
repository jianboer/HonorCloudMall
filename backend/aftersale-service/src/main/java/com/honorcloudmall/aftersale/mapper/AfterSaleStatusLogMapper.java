package com.honorcloudmall.aftersale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.aftersale.domain.AfterSaleStatusLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AfterSaleStatusLogMapper extends BaseMapper<AfterSaleStatusLog> {
  AfterSaleStatusLog selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
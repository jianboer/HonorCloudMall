package com.honorcloudmall.aftersale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.aftersale.domain.AfterSaleRequest;

@org.apache.ibatis.annotations.Mapper
public interface AfterSaleRequestMapper extends BaseMapper<AfterSaleRequest> {
  AfterSaleRequest selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
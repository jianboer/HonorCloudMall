package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.PointsLedger;

@org.apache.ibatis.annotations.Mapper
public interface PointsLedgerMapper extends BaseMapper<PointsLedger> {
  PointsLedger selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
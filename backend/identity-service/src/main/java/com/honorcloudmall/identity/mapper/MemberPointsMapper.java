package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.MemberPoints;

@org.apache.ibatis.annotations.Mapper
public interface MemberPointsMapper extends BaseMapper<MemberPoints> {
  MemberPoints selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
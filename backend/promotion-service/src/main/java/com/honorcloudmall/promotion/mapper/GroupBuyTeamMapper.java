package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.GroupBuyTeam;

@org.apache.ibatis.annotations.Mapper
public interface GroupBuyTeamMapper extends BaseMapper<GroupBuyTeam> {
  GroupBuyTeam selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.GroupBuyMember;

@org.apache.ibatis.annotations.Mapper
public interface GroupBuyMemberMapper extends BaseMapper<GroupBuyMember> {
  GroupBuyMember selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
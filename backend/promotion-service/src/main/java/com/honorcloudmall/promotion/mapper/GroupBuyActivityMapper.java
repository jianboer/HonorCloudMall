package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.GroupBuyActivity;

@org.apache.ibatis.annotations.Mapper
public interface GroupBuyActivityMapper extends BaseMapper<GroupBuyActivity> {
  GroupBuyActivity selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
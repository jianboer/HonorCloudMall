package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.GroupBuyTeam;
import org.apache.ibatis.annotations.Param;

public interface GroupBuyTeamMapper extends BaseMapper<GroupBuyTeam> {

  GroupBuyTeam selectByShareCode(@Param("shareCode") String shareCode);
}
package com.honorcloudmall.promotion.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.promotion.domain.GroupBuyMember;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface GroupBuyMemberMapper extends BaseMapper<GroupBuyMember> {

  List<GroupBuyMember> selectByTeamId(@Param("teamId") Long teamId);

  long countByTeamIdAndUserId(@Param("teamId") Long teamId, @Param("userId") Long userId);
}
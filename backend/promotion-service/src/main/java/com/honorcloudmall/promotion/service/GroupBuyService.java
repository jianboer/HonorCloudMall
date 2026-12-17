package com.honorcloudmall.promotion.service;

import com.honorcloudmall.promotion.domain.GroupBuyActivity;
import com.honorcloudmall.promotion.dto.GroupBuyOrderContext;
import com.honorcloudmall.promotion.dto.GroupBuyTeamDto;
import java.util.List;

public interface GroupBuyService {

  List<GroupBuyActivity> ongoing();

  GroupBuyTeamDto getTeam(Long teamId);

  GroupBuyTeamDto getTeamByCode(String shareCode);

  GroupBuyTeamDto openTeam(Long activityId, Long userId);

  GroupBuyTeamDto joinTeam(Long teamId, Long userId);

  GroupBuyTeamDto joinByCode(String shareCode, Long userId);

  GroupBuyOrderContext consumeForOrder(Long userId, Long teamId);
}
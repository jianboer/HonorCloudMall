package com.honorcloudmall.promotion.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.promotion.domain.GroupBuyActivity;
import com.honorcloudmall.promotion.dto.GroupBuyOrderContext;
import com.honorcloudmall.promotion.dto.GroupBuyTeamDto;
import com.honorcloudmall.promotion.service.GroupBuyService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/group-buy")
public class GroupBuyController {
  private final GroupBuyService groupBuyService;

  public GroupBuyController(GroupBuyService groupBuyService) {
    this.groupBuyService = groupBuyService;
  }

  @GetMapping("/ongoing")
  public ApiResponse<List<GroupBuyActivity>> ongoing() {
    return ApiResponse.ok(groupBuyService.ongoing());
  }

  @GetMapping("/teams/{id}")
  public ApiResponse<GroupBuyTeamDto> team(@PathVariable Long id) {
    return ApiResponse.ok(groupBuyService.getTeam(id));
  }

  @GetMapping("/teams/code/{shareCode}")
  public ApiResponse<GroupBuyTeamDto> teamByCode(@PathVariable String shareCode) {
    return ApiResponse.ok(groupBuyService.getTeamByCode(shareCode));
  }

  @PostMapping("/activities/{activityId}/open")
  public ApiResponse<GroupBuyTeamDto> open(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long activityId) {
    return ApiResponse.ok(groupBuyService.openTeam(activityId, userId));
  }

  @PostMapping("/teams/{teamId}/join")
  public ApiResponse<GroupBuyTeamDto> join(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long teamId) {
    return ApiResponse.ok(groupBuyService.joinTeam(teamId, userId));
  }

  @PostMapping("/teams/join-by-code")
  public ApiResponse<GroupBuyTeamDto> joinByCode(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody Map<String, String> body) {
    return ApiResponse.ok(groupBuyService.joinByCode(body.get("shareCode"), userId));
  }

  @PostMapping("/internal/consume")
  public ApiResponse<GroupBuyOrderContext> consume(@RequestBody Map<String, Object> body) {
    Long userId = Long.valueOf(body.get("userId").toString());
    Long teamId = Long.valueOf(body.get("teamId").toString());
    return ApiResponse.ok(groupBuyService.consumeForOrder(userId, teamId));
  }
}
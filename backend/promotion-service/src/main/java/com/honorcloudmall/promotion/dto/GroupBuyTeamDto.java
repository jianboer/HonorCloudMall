package com.honorcloudmall.promotion.dto;

import com.honorcloudmall.promotion.domain.GroupBuyActivity;
import java.time.LocalDateTime;
import java.util.List;

public record GroupBuyTeamDto(
    Long teamId,
    String shareCode,
    String status,
    int memberCount,
    int requiredMembers,
    LocalDateTime expireAt,
    GroupBuyActivity activity,
    List<Long> memberUserIds,
    String shareUrl) {}
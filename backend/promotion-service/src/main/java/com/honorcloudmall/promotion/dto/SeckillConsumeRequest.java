package com.honorcloudmall.promotion.dto;

import jakarta.validation.constraints.NotNull;

public record SeckillConsumeRequest(@NotNull Long userId, @NotNull Long activityId) {}
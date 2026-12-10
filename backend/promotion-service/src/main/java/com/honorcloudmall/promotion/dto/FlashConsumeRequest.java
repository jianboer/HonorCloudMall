package com.honorcloudmall.promotion.dto;

import jakarta.validation.constraints.NotNull;

public record FlashConsumeRequest(@NotNull Long userId, @NotNull Long flashItemId) {}
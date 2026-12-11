package com.honorcloudmall.trade.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SpecSwapInfoDto(
    boolean canSwap,
    String reason,
    int windowMinutes,
    LocalDateTime deadline,
    Long remainingSeconds,
    List<SpecSwapOptionDto> options) {}

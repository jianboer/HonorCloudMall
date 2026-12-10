package com.honorcloudmall.identity.dto;

import java.util.List;

public record GrowthOverviewDto(
    int level,
    int growthValue,
    boolean checkedInToday,
    List<GrowthTaskViewDto> tasks) {}
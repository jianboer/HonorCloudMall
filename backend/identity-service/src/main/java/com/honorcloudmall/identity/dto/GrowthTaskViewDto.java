package com.honorcloudmall.identity.dto;

public record GrowthTaskViewDto(
    String taskCode,
    String title,
    String description,
    boolean completed,
    boolean claimed,
    int growthReward,
    int pointsReward) {}
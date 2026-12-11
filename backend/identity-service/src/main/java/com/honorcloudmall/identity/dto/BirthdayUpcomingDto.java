package com.honorcloudmall.identity.dto;

import java.util.List;

public record BirthdayUpcomingDto(
    Long id,
    String personName,
    String relationType,
    String relationLabel,
    int birthdayMonth,
    int birthdayDay,
    Integer birthYear,
    int daysUntil,
    boolean isToday,
    int remindDays,
    String note,
    String giftHint,
    List<String> giftKeywords) {}

package com.honorcloudmall.identity.dto;

public record BirthdayContactSaveRequest(
    Long id,
    String personName,
    String relationType,
    Integer birthdayMonth,
    Integer birthdayDay,
    Integer birthYear,
    Integer remindDays,
    String note) {}

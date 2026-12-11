package com.honorcloudmall.trade.dto;

import java.time.LocalDate;
import java.util.List;

public record DeliveryConflictResult(
    LocalDate thisOrderEta,
    boolean conflict,
    int conflictCount,
    List<DeliverySlotDto> upcoming,
    List<LocalDate> suggestedDates,
    String summary) {}

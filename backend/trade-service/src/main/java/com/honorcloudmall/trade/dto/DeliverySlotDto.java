package com.honorcloudmall.trade.dto;

import java.time.LocalDate;

public record DeliverySlotDto(
    Long orderId,
    String orderNo,
    String status,
    LocalDate estimatedDate,
    String deliveryPreference,
    boolean preferred) {}

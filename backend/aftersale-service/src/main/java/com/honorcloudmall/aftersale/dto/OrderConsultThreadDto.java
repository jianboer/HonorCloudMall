package com.honorcloudmall.aftersale.dto;

import java.time.LocalDateTime;

public record OrderConsultThreadDto(
    Long id,
    Long orderId,
    String orderNo,
    String status,
    String subject,
    LocalDateTime lastMessageAt,
    String lastPreview,
    LocalDateTime createdAt) {}
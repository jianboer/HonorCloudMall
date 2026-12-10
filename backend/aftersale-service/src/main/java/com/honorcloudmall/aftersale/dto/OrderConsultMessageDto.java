package com.honorcloudmall.aftersale.dto;

import java.time.LocalDateTime;

public record OrderConsultMessageDto(
    Long id, String senderRole, Long senderId, String content, LocalDateTime createdAt) {}
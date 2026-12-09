package com.honorcloudmall.aftersale.dto;

import java.time.LocalDateTime;

public record AfterSaleTimelineItem(String status, String note, LocalDateTime createdAt) {}
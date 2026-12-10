package com.honorcloudmall.aftersale.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OpenOrderConsultRequest(
    @NotNull Long orderId,
    @Size(max = 2000) String content,
    @Size(max = 128) String subject) {}
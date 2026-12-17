package com.honorcloudmall.product.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record ProductAlertSubscribeRequest(
    @NotBlank String alertType,
    BigDecimal targetPrice) {}
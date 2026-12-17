package com.honorcloudmall.trade.dto;

import jakarta.validation.constraints.NotBlank;

public record ShipOrderRequest(@NotBlank String shippingCompany, @NotBlank String trackingNo) {}
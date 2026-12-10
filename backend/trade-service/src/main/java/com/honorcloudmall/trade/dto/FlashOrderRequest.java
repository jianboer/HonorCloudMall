package com.honorcloudmall.trade.dto;

import jakarta.validation.constraints.NotNull;

public record FlashOrderRequest(
    @NotNull Long flashItemId,
    Long addressId,
    String remark) {}
package com.honorcloudmall.trade.dto;

import jakarta.validation.constraints.NotNull;

public record SeckillOrderRequest(
    @NotNull Long seckillActivityId,
    Long addressId,
    String remark) {}
package com.honorcloudmall.trade.dto;

import jakarta.validation.constraints.NotNull;

public record SwapSpecRequest(@NotNull Long newSkuId) {}

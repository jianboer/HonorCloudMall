package com.honorcloudmall.inventory.dto;

import jakarta.validation.constraints.NotNull;

public record StockAdjustRequest(@NotNull Long skuId, @NotNull Integer available) {}
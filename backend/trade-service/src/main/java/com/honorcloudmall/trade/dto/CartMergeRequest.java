package com.honorcloudmall.trade.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CartMergeRequest(@NotNull @Valid List<CartAddRequest> lines) {}
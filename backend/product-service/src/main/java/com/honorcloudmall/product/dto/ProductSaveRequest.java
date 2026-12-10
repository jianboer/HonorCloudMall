package com.honorcloudmall.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ProductSaveRequest(
    @NotNull Long categoryId,
    @NotBlank String name,
    String subtitle,
    String coverUrl,
    Long shopId,
    Long brandId,
    List<SkuSaveRequest> skus
) {}
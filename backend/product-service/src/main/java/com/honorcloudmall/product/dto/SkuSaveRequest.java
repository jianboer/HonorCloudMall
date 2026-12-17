package com.honorcloudmall.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SkuSaveRequest(
    Long id,
    @NotBlank String skuName,
    @NotNull BigDecimal price,
    String attrsJson
) {}
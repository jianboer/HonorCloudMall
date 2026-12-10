package com.honorcloudmall.product.dto;

import jakarta.validation.constraints.NotBlank;

public record BrandSaveRequest(
    @NotBlank(message = "品牌名称不能为空") String name,
    Long shopId,
    String logoUrl) {}
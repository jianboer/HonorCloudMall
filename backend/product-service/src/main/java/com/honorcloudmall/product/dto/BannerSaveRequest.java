package com.honorcloudmall.product.dto;

import jakarta.validation.constraints.NotBlank;

public record BannerSaveRequest(
    @NotBlank String title,
    @NotBlank String imageUrl,
    String linkUrl,
    Integer sortOrder
) {}
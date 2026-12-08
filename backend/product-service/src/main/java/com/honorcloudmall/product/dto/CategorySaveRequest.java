package com.honorcloudmall.product.dto;

import jakarta.validation.constraints.NotBlank;

public record CategorySaveRequest(
    @NotBlank String name,
    Long parentId,
    Integer sortOrder) {}
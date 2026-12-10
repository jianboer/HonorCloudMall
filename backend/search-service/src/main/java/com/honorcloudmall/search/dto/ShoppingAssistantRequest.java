package com.honorcloudmall.search.dto;

import jakarta.validation.constraints.NotBlank;

public record ShoppingAssistantRequest(@NotBlank String query) {}
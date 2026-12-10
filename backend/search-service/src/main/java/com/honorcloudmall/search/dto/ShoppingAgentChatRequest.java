package com.honorcloudmall.search.dto;

import jakarta.validation.constraints.NotBlank;

public record ShoppingAgentChatRequest(@NotBlank String query) {}
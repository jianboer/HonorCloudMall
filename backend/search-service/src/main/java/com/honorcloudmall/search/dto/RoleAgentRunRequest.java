package com.honorcloudmall.search.dto;

import jakarta.validation.constraints.NotBlank;

public record RoleAgentRunRequest(@NotBlank String query, Long shopId) {}
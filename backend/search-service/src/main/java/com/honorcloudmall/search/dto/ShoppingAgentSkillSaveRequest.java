package com.honorcloudmall.search.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record ShoppingAgentSkillSaveRequest(
    @NotBlank String skillCode,
    @NotBlank String title,
    Map<String, Object> config,
    Boolean enabled,
    Integer sortOrder) {}
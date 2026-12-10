package com.honorcloudmall.search.dto;

import java.util.Map;

public record ShoppingAgentSkillDto(
    Long id,
    String skillCode,
    String title,
    Map<String, Object> config,
    boolean enabled,
    int sortOrder) {}
package com.honorcloudmall.search.dto;

import java.util.Map;

public record AgentSkillTemplateDto(
    String skillCode,
    String title,
    String description,
    Map<String, Object> defaultConfig) {}
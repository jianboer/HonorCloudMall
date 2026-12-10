package com.honorcloudmall.search.dto;

public record AgentToolPermissionDto(
    String toolName,
    String label,
    String category,
    String description,
    boolean enabled) {}
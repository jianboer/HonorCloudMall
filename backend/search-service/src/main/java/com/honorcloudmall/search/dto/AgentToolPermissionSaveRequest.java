package com.honorcloudmall.search.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AgentToolPermissionSaveRequest(@NotNull List<Item> permissions) {
  public record Item(@NotBlank String toolName, @NotNull Boolean enabled) {}
}
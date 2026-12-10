package com.honorcloudmall.search.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record RoleAgentRunRequest(
    @NotBlank String query,
    Long shopId,
    List<AgentConversationMessage> history) {}

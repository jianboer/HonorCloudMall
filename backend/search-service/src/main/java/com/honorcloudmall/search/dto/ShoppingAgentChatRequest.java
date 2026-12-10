package com.honorcloudmall.search.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record ShoppingAgentChatRequest(
    @NotBlank String query,
    List<AgentConversationMessage> history) {}

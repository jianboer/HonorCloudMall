package com.honorcloudmall.search.dto;

import com.honorcloudmall.search.domain.SearchProductIndex;
import java.util.List;
import java.util.Map;

public record ShoppingAgentChatResponse(
    String agentName,
    String mode,
    String explanation,
    Map<String, Object> parsedFilters,
    List<String> appliedSkills,
    List<SearchProductIndex> recommendations) {}
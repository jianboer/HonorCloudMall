package com.honorcloudmall.search.dto;

import com.honorcloudmall.search.domain.SearchProductIndex;
import java.util.List;
import java.util.Map;

public record ShoppingAssistantResponse(
    String mode,
    String explanation,
    Map<String, Object> parsedFilters,
    List<SearchProductIndex> recommendations) {}
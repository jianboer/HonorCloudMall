package com.honorcloudmall.search.dto;

import java.util.List;

public record RecommendForYouResponse(
    List<String> profileTags,
    List<String> relatedTags,
    String explanation,
    List<RecommendItemDto> items) {}

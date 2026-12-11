package com.honorcloudmall.search.dto;

import java.util.List;

public record CheckoutRelatedResponse(
    List<String> seedTags,
    List<String> relatedTags,
    String explanation,
    List<CheckoutRelatedItemDto> items) {}

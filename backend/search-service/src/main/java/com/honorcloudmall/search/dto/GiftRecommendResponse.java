package com.honorcloudmall.search.dto;

import com.honorcloudmall.search.domain.SearchProductIndex;
import java.math.BigDecimal;
import java.util.List;

public record GiftRecommendResponse(
    String relationType,
    String relationLabel,
    String explanation,
    List<String> keywords,
    List<SearchProductIndex> products,
    List<GiftBundleDto> bundles) {

  public record GiftBundleDto(
      Long id,
      String code,
      String title,
      String subtitle,
      BigDecimal bundlePrice,
      String reason) {}
}

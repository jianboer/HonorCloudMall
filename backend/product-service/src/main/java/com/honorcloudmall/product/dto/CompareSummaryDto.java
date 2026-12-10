package com.honorcloudmall.product.dto;

import java.util.List;

public record CompareSummaryDto(String summaryText, List<String> diffHighlights) {}
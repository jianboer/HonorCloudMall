package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.dto.CompareSummaryDto;
import com.honorcloudmall.product.service.CompareInsightService;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/compare")
public class CompareInsightController {
  private final CompareInsightService compareInsightService;

  public CompareInsightController(CompareInsightService compareInsightService) {
    this.compareInsightService = compareInsightService;
  }

  @GetMapping("/summary")
  public ApiResponse<CompareSummaryDto> summary(@RequestParam String ids) {
    List<Long> productIds = Arrays.stream(ids.split(","))
        .map(String::trim)
        .filter(s -> !s.isEmpty())
        .map(Long::valueOf)
        .collect(Collectors.toList());
    return ApiResponse.ok(compareInsightService.summarize(productIds));
  }
}
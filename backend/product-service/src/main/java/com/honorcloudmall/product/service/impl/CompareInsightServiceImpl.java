package com.honorcloudmall.product.service.impl;

import com.honorcloudmall.product.dto.CompareSummaryDto;
import com.honorcloudmall.product.dto.ProductDetailDto;
import com.honorcloudmall.product.service.CompareInsightService;
import com.honorcloudmall.product.service.ProductCatalogService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CompareInsightServiceImpl implements CompareInsightService {
  private final ProductCatalogService catalogService;

  public CompareInsightServiceImpl(ProductCatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @Override
  public CompareSummaryDto summarize(List<Long> productIds) {
    if (productIds == null || productIds.size() < 2) {
      return new CompareSummaryDto("请至少选择 2 款商品对比。", List.of());
    }
    List<ProductDetailDto> details = new ArrayList<>();
    for (Long id : productIds) {
      details.add(catalogService.detail(id));
    }
    ProductDetailDto cheapest = details.stream()
        .min(Comparator.comparing(p -> p.minPrice() != null ? p.minPrice() : BigDecimal.ZERO))
        .orElse(details.get(0));
    ProductDetailDto bestSales = details.stream()
        .max(Comparator.comparing(p -> p.salesCount() != null ? p.salesCount() : 0))
        .orElse(details.get(0));
    List<String> highlights = new ArrayList<>();
    for (ProductDetailDto p : details) {
      if (p.id().equals(cheapest.id())) {
        highlights.add(p.name() + "：价格更低");
      }
      if (p.id().equals(bestSales.id())) {
        highlights.add(p.name() + "：销量更高");
      }
      if (p.subtitle() != null && (p.subtitle().contains("快充") || p.subtitle().contains("续航"))) {
        highlights.add(p.name() + "：卖点侧重续航/快充");
      }
    }
    String summary = "主要差异：价格（" + cheapest.name() + " 更省）、销量（"
        + bestSales.name() + " 更高），请结合卖点与规格选型。";
    return new CompareSummaryDto(summary, highlights);
  }
}
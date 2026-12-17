package com.honorcloudmall.search.config;

import com.honorcloudmall.search.mapper.SearchProductIndexMapper;
import com.honorcloudmall.search.service.ProductSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SearchIndexBootstrap implements CommandLineRunner {
  private static final Logger log = LoggerFactory.getLogger(SearchIndexBootstrap.class);

  private final SearchProductIndexMapper indexMapper;
  private final ProductSearchService productSearchService;

  public SearchIndexBootstrap(SearchProductIndexMapper indexMapper, ProductSearchService productSearchService) {
    this.indexMapper = indexMapper;
    this.productSearchService = productSearchService;
  }

  @Override
  public void run(String... args) {
    Long count = indexMapper.selectCount(null);
    if (count != null && count > 0) {
      return;
    }
    try {
      int n = productSearchService.importAll();
      log.info("Search index bootstrap imported {} products", n);
    } catch (Exception ex) {
      log.warn("Search index bootstrap skipped: {}", ex.getMessage());
    }
  }
}
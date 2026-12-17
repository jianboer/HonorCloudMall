package com.honorcloudmall.search.service;

import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.domain.SearchProductIndex;
import java.math.BigDecimal;

public interface ProductSearchService {

  int importAll();

  PageResult<SearchProductIndex> search(
      String keyword,
      Long brandId,
      Long categoryId,
      Long shopId,
      BigDecimal minPrice,
      BigDecimal maxPrice,
      Integer sort,
      int page,
      int size);

  void syncProductById(Long productId);

  void removeProduct(Long productId);
}
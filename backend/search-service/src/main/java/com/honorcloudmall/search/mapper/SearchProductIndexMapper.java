package com.honorcloudmall.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.SearchProductIndex;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SearchProductIndexMapper extends BaseMapper<SearchProductIndex> {

  long countAll();

  int deleteAll();

  long countSearch(
      @Param("keyword") String keyword,
      @Param("brandId") Long brandId,
      @Param("categoryId") Long categoryId,
      @Param("shopId") Long shopId,
      @Param("minPrice") BigDecimal minPrice,
      @Param("maxPrice") BigDecimal maxPrice);

  List<SearchProductIndex> selectSearch(
      @Param("keyword") String keyword,
      @Param("brandId") Long brandId,
      @Param("categoryId") Long categoryId,
      @Param("shopId") Long shopId,
      @Param("minPrice") BigDecimal minPrice,
      @Param("maxPrice") BigDecimal maxPrice,
      @Param("sortMode") int sortMode,
      @Param("offset") long offset,
      @Param("limit") int limit);
}

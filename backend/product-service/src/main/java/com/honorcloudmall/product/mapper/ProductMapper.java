package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.honorcloudmall.product.domain.Product;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface ProductMapper extends BaseMapper<Product> {

  List<Long> selectIdListByShopId(@Param("shopId") Long shopId);

  long countByBrandId(@Param("brandId") Long brandId);

  List<Long> selectDistinctBrandIdsByShopId(@Param("shopId") Long shopId);

  List<Long> selectIdListByShopIdLimited(@Param("shopId") Long shopId, @Param("limit") int limit);

  Product selectByName(@Param("name") String name);

  IPage<Product> selectCatalogPage(IPage<Product> page, @Param("keyword") String keyword);

  IPage<Product> searchProductsPage(
      IPage<Product> page,
      @Param("onlyApproved") boolean onlyApproved,
      @Param("keyword") String keyword,
      @Param("categoryId") Long categoryId,
      @Param("brandId") Long brandId,
      @Param("shopId") Long shopId,
      @Param("minPrice") BigDecimal minPrice,
      @Param("maxPrice") BigDecimal maxPrice,
      @Param("sort") String sort);

  IPage<Product> selectPendingPage(IPage<Product> page);

  List<Product> selectOnSaleOrdered(@Param("orderMode") String orderMode, @Param("limit") int limit);
}
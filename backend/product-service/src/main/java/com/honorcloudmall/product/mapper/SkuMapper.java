package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Sku;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SkuMapper extends BaseMapper<Sku> {
  List<Long> selectIdListByProductIds(@Param("productIds") List<Long> productIds);
  List<Sku> selectByProductId(@Param("productId") Long productId);
  Sku selectCheapestByProductId(@Param("productId") Long productId);
  long countByProductIdAndSkuName(@Param("productId") Long productId, @Param("skuName") String skuName);
}

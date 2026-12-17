package com.honorcloudmall.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.inventory.domain.SkuStock;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SkuStockMapper extends BaseMapper<SkuStock> {

  List<SkuStock> selectLowStock(@Param("threshold") int threshold, @Param("limit") int limit);

  long countLowStock(@Param("threshold") int threshold);

  List<SkuStock> selectLowStockForSkus(
      @Param("skuIds") List<Long> skuIds,
      @Param("threshold") int threshold,
      @Param("limit") int limit);
}

package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Brand;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface BrandMapper extends BaseMapper<Brand> {
  Brand selectByName(@Param("name") String name);
  long countByName(@Param("name") String name);
  List<Brand> selectForShopListing(@Param("shopId") Long shopId);
  List<Brand> selectOrderedWithLimit(@Param("limit") int limit);
}

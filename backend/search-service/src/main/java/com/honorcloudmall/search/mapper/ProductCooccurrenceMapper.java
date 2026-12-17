package com.honorcloudmall.search.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.search.domain.ProductCooccurrence;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface ProductCooccurrenceMapper extends BaseMapper<ProductCooccurrence> {
  ProductCooccurrence selectByPair(@Param("productIdA") Long productIdA, @Param("productIdB") Long productIdB);
  int updateByPair(ProductCooccurrence row);
  List<ProductCooccurrence> selectByProductIdOrderByHits(@Param("productId") Long productId, @Param("limit") int limit);
}

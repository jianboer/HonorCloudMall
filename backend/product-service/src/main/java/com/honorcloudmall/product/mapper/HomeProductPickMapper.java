package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.HomeProductPick;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface HomeProductPickMapper extends BaseMapper<HomeProductPick> {
  List<HomeProductPick> selectByPickTypeOrdered(@Param("pickType") String pickType, @Param("limit") int limit);
  long countByPickTypeAndProductId(@Param("pickType") String pickType, @Param("productId") Long productId);
}

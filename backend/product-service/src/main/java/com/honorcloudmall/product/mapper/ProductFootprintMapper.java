package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.ProductFootprint;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface ProductFootprintMapper extends BaseMapper<ProductFootprint> {
  List<ProductFootprint> selectRecentByUser(@Param("userId") Long userId, @Param("limit") int limit);
  List<ProductFootprint> selectByUserSince(@Param("userId") Long userId, @Param("since") LocalDateTime since, @Param("limit") int limit);
}

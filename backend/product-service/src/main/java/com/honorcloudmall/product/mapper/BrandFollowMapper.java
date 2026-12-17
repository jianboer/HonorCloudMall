package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.BrandFollow;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface BrandFollowMapper extends BaseMapper<BrandFollow> {
  long countByUserAndBrand(@Param("userId") Long userId, @Param("brandId") Long brandId);
  int deleteByUserAndBrand(@Param("userId") Long userId, @Param("brandId") Long brandId);
  List<BrandFollow> selectByUserOrdered(@Param("userId") Long userId);
}

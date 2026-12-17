package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.Banner;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface BannerMapper extends BaseMapper<Banner> {
  List<Banner> selectActiveByShopId(@Param("shopId") Long shopId);
}

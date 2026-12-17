package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.ShopFollow;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface ShopFollowMapper extends BaseMapper<ShopFollow> {
  long countByUserAndShop(@Param("userId") Long userId, @Param("shopId") Long shopId);
  int deleteByUserAndShop(@Param("userId") Long userId, @Param("shopId") Long shopId);
  List<ShopFollow> selectByUserOrdered(@Param("userId") Long userId);
}

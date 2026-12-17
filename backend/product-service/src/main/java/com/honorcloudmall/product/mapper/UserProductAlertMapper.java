package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.UserProductAlert;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface UserProductAlertMapper extends BaseMapper<UserProductAlert> {
  List<UserProductAlert> selectByUserOrdered(@Param("userId") Long userId);
  UserProductAlert selectByUserProductAndType(@Param("userId") Long userId, @Param("productId") Long productId, @Param("alertType") String alertType);
  int deleteByUserProductAndType(@Param("userId") Long userId, @Param("productId") Long productId, @Param("alertType") String alertType);
  List<UserProductAlert> selectPending();
}

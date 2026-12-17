package com.honorcloudmall.product.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.DeviceProfile;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface DeviceProfileMapper extends BaseMapper<DeviceProfile> {
  long countByOrderId(@Param("orderId") Long orderId);
  List<DeviceProfile> selectByUserOrdered(@Param("userId") Long userId);
}

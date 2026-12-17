package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.UserAddress;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserAddressMapper extends BaseMapper<UserAddress> {

  List<UserAddress> selectByUserId(@Param("userId") Long userId);

  int clearDefaultByUserId(@Param("userId") Long userId);

  long countDuplicate(
      @Param("userId") Long userId,
      @Param("receiverName") String receiverName,
      @Param("receiverPhone") String receiverPhone,
      @Param("detail") String detail,
      @Param("excludeId") Long excludeId);
}

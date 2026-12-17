package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.UserCheckIn;
import java.time.LocalDate;
import org.apache.ibatis.annotations.Param;

public interface UserCheckInMapper extends BaseMapper<UserCheckIn> {

  long countByUserIdAndCheckDate(@Param("userId") Long userId, @Param("checkDate") LocalDate checkDate);
}

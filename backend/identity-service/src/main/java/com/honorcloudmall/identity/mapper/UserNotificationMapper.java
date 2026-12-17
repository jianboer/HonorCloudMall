package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.UserNotification;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserNotificationMapper extends BaseMapper<UserNotification> {

  List<UserNotification> selectByUserIdLimited(@Param("userId") Long userId, @Param("limit") int limit);
}

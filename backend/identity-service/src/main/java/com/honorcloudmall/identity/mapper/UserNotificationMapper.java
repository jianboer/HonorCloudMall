package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.UserNotification;

@org.apache.ibatis.annotations.Mapper
public interface UserNotificationMapper extends BaseMapper<UserNotification> {
  UserNotification selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
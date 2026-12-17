package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.User;

@org.apache.ibatis.annotations.Mapper
public interface UserMapper extends BaseMapper<User> {
  User selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
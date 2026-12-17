package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.UserAddress;

@org.apache.ibatis.annotations.Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
  UserAddress selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
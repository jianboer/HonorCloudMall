package com.honorcloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.product.domain.UserProductAlert;

@org.apache.ibatis.annotations.Mapper
public interface UserProductAlertMapper extends BaseMapper<UserProductAlert> {
  UserProductAlert selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.UserWallet;

@org.apache.ibatis.annotations.Mapper
public interface UserWalletMapper extends BaseMapper<UserWallet> {
  UserWallet selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
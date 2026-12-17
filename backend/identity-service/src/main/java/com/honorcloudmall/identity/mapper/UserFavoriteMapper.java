package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.UserFavorite;

@org.apache.ibatis.annotations.Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {
  UserFavorite selectByIdXml(@org.apache.ibatis.annotations.Param("id") Long id);}
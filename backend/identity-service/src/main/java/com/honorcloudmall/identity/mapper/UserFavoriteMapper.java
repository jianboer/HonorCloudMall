package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.UserFavorite;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {

  List<UserFavorite> selectByUserId(@Param("userId") Long userId);

  long countByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

  int deleteByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
}

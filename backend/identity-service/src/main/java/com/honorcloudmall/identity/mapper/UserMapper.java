package com.honorcloudmall.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.honorcloudmall.identity.domain.User;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserMapper extends BaseMapper<User> {

  long countByUsername(@Param("username") String username);

  User selectByUsername(@Param("username") String username);

  List<User> selectAllOrderByIdDesc();
}

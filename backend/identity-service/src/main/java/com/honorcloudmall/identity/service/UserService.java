package com.honorcloudmall.identity.service;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.User;
import com.honorcloudmall.identity.dto.UserProfileResponse;
import com.honorcloudmall.identity.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  private final UserMapper userMapper;

  public UserService(UserMapper userMapper) {
    this.userMapper = userMapper;
  }

  public UserProfileResponse profile(Long userId) {
    User user = userMapper.selectById(userId);
    if (user == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "用户不存在");
    }
    return new UserProfileResponse(user.getId(), user.getUsername(), user.getNickname(), user.getPhone(), user.getRole());
  }
}
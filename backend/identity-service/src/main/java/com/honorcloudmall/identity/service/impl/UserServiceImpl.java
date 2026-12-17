package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.identity.service.*;

import com.honorcloudmall.identity.service.UserService;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.User;
import com.honorcloudmall.identity.dto.UserProfileResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.identity.dto.PasswordChangeRequest;
import com.honorcloudmall.identity.dto.ProfileUpdateRequest;
import com.honorcloudmall.identity.mapper.UserMapper;
import com.honorcloudmall.identity.support.PhoneValidator;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;

  public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
    this.userMapper = userMapper;
    this.passwordEncoder = passwordEncoder;
  }

  public UserProfileResponse profile(Long userId) {
    User user = requireUser(userId);
    return new UserProfileResponse(user.getId(), user.getUsername(), user.getNickname(), user.getPhone(), user.getRole());
  }

  public void updateProfile(Long userId, ProfileUpdateRequest request) {
    User user = requireUser(userId);
    if (request.nickname() != null) {
      user.setNickname(request.nickname());
    }
    if (request.phone() != null) {
      PhoneValidator.requireValidIfPresent(request.phone());
      user.setPhone(request.phone().trim());
    }
    userMapper.updateById(user);
  }

  public void changePassword(Long userId, PasswordChangeRequest request) {
    User user = requireUser(userId);
    if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "原密码错误");
    }
    user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    userMapper.updateById(user);
  }

  public List<User> listAll() {
    return userMapper.selectList(new LambdaQueryWrapper<User>().orderByDesc(User::getId));
  }

  public void setStatus(Long userId, int status) {
    User user = requireUser(userId);
    user.setStatus(status);
    userMapper.updateById(user);
  }

  private User requireUser(Long userId) {
    User user = userMapper.selectById(userId);
    if (user == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "用户不存在");
    }
    return user;
  }
}
package com.honorcloudmall.identity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.security.JwtProperties;
import com.honorcloudmall.common.security.JwtUtils;
import com.honorcloudmall.identity.domain.User;
import com.honorcloudmall.identity.dto.LoginRequest;
import com.honorcloudmall.identity.dto.LoginResponse;
import com.honorcloudmall.identity.dto.RegisterRequest;
import com.honorcloudmall.identity.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final JwtProperties jwtProperties;

  public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtProperties jwtProperties) {
    this.userMapper = userMapper;
    this.passwordEncoder = passwordEncoder;
    this.jwtProperties = jwtProperties;
  }

  public LoginResponse register(RegisterRequest request) {
    Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, request.username()));
    if (count > 0) {
      throw new BusinessException(ErrorCodes.CONFLICT, "用户名已存在");
    }
    User user = new User();
    user.setUsername(request.username());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setNickname(request.nickname() != null && !request.nickname().isBlank() ? request.nickname() : request.username());
    user.setRole(ServiceConstants.ROLE_BUYER);
    user.setStatus(1);
    userMapper.insert(user);
    return login(new LoginRequest(request.username(), request.password()));
  }

  public LoginResponse login(LoginRequest request) {
    User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, request.username()));
    if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "用户名或密码错误");
    }
    if (user.getStatus() != null && user.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.FORBIDDEN, "账号已禁用");
    }
    String token = JwtUtils.createToken(jwtProperties, user.getId(), user.getUsername(), user.getRole());
    return new LoginResponse(token, user.getId(), user.getUsername(), user.getNickname(), user.getRole());
  }
}
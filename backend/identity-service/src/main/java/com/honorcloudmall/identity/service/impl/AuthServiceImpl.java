package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.identity.service.*;

import com.honorcloudmall.identity.service.AuthService;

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
import com.honorcloudmall.identity.dto.ResetPasswordRequest;
import com.honorcloudmall.common.redis.RateLimitService;
import com.honorcloudmall.identity.mapper.UserMapper;
import java.time.Duration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final JwtProperties jwtProperties;
  private final RateLimitService rateLimitService;
  private final RefreshTokenService refreshTokenService;
  private final SmsMockService smsMockService;

  public AuthServiceImpl(
      UserMapper userMapper,
      PasswordEncoder passwordEncoder,
      JwtProperties jwtProperties,
      RateLimitService rateLimitService,
      RefreshTokenService refreshTokenService,
      SmsMockService smsMockService) {
    this.userMapper = userMapper;
    this.passwordEncoder = passwordEncoder;
    this.jwtProperties = jwtProperties;
    this.rateLimitService = rateLimitService;
    this.refreshTokenService = refreshTokenService;
    this.smsMockService = smsMockService;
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
    boolean ok = rateLimitService.allow("login:" + request.username(), 20, Duration.ofMinutes(1));
    if (!ok) {
      throw new BusinessException(ErrorCodes.TOO_MANY_REQUESTS, "登录过于频繁，请稍后再试");
    }
    User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, request.username()));
    if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "用户名或密码错误");
    }
    if (user.getStatus() != null && user.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.FORBIDDEN, "账号已禁用");
    }
    return buildLoginResponse(user);
  }

  public LoginResponse refresh(String refreshToken) {
    RefreshTokenService.UserSnapshot snap = refreshTokenService.consume(refreshToken);
    User user = userMapper.selectById(snap.userId());
    if (user == null || user.getStatus() != null && user.getStatus() == 0) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "用户不可用");
    }
    return buildLoginResponse(user);
  }

  public String sendSmsCode(String phone) {
    return smsMockService.send(phone);
  }

  public void resetPassword(ResetPasswordRequest request) {
    User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, request.username()));
    if (user == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "用户不存在");
    }
    String boundPhone = user.getPhone();
    if (boundPhone != null && !boundPhone.isBlank()) {
      if (request.phone() == null || request.phone().isBlank()) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "该账号已绑定手机，请填写手机号并获取验证码");
      }
      if (!boundPhone.trim().equals(request.phone().trim())) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "手机号与账号不匹配");
      }
      smsMockService.verify(request.phone(), request.smsCode());
    } else if (request.phone() != null && !request.phone().isBlank()) {
      smsMockService.verify(request.phone(), request.smsCode());
    }
    user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    userMapper.updateById(user);
  }

  private LoginResponse buildLoginResponse(User user) {
    String token = JwtUtils.createToken(jwtProperties, user.getId(), user.getUsername(), user.getRole());
    String refresh = refreshTokenService.issue(user);
    return new LoginResponse(token, user.getId(), user.getUsername(), user.getNickname(), user.getRole(), refresh);
  }
}
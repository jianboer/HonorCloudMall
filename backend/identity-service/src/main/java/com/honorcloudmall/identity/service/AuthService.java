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
import com.honorcloudmall.identity.dto.ResetPasswordRequest;
import com.honorcloudmall.common.redis.RateLimitService;
import com.honorcloudmall.identity.mapper.UserMapper;
import java.time.Duration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

public interface AuthService {
  public LoginResponse register(RegisterRequest request);
  public LoginResponse login(LoginRequest request);
  public LoginResponse refresh(String refreshToken);
  public String sendSmsCode(String phone);
  public void resetPassword(ResetPasswordRequest request);
}

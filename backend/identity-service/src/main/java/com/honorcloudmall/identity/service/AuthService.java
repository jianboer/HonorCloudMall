package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.dto.LoginRequest;
import com.honorcloudmall.identity.dto.LoginResponse;
import com.honorcloudmall.identity.dto.RegisterRequest;
import com.honorcloudmall.identity.dto.ResetPasswordRequest;

public interface AuthService {

  LoginResponse register(RegisterRequest request);

  LoginResponse login(LoginRequest request);

  LoginResponse refresh(String refreshToken);

  String sendSmsCode(String phone);

  void resetPassword(ResetPasswordRequest request);
}
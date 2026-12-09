package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.identity.dto.LoginRequest;
import com.honorcloudmall.identity.dto.LoginResponse;
import com.honorcloudmall.identity.dto.RegisterRequest;
import com.honorcloudmall.identity.dto.ResetPasswordRequest;
import com.honorcloudmall.identity.service.AuthService;
import jakarta.validation.Valid;
import com.honorcloudmall.identity.dto.RefreshTokenRequest;
import com.honorcloudmall.identity.dto.SmsSendRequest;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  public ApiResponse<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
    return ApiResponse.ok(authService.register(request));
  }

  @PostMapping("/login")
  public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    return ApiResponse.ok(authService.login(request));
  }

  @PostMapping("/refresh")
  public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
    return ApiResponse.ok(authService.refresh(request.refreshToken()));
  }

  @PostMapping("/sms/send")
  public ApiResponse<Map<String, String>> sendSms(@Valid @RequestBody SmsSendRequest request) {
    String code = authService.sendSmsCode(request.phone());
    return ApiResponse.ok(Map.of("mockCode", code, "message", "演示环境验证码已发送（见 mockCode）"));
  }

  @PostMapping("/reset-password")
  public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
    authService.resetPassword(request);
    return ApiResponse.ok();
  }
}
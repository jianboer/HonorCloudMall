package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.identity.dto.LoginRequest;
import com.honorcloudmall.identity.dto.LoginResponse;
import com.honorcloudmall.identity.dto.RegisterRequest;
import com.honorcloudmall.identity.dto.ResetPasswordRequest;
import com.honorcloudmall.identity.service.AuthService;
import jakarta.validation.Valid;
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

  /** 课设 Mock：凭用户名重置密码（无短信验证）。 */
  @PostMapping("/reset-password")
  public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
    authService.resetPassword(request);
    return ApiResponse.ok();
  }
}
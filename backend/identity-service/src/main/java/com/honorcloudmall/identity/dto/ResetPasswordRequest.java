package com.honorcloudmall.identity.dto;

import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(
    @NotBlank String username,
    @NotBlank String newPassword,
    String phone,
    String smsCode) {}
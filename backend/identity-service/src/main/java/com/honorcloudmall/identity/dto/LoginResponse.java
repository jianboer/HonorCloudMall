package com.honorcloudmall.identity.dto;

public record LoginResponse(
    String token,
    Long userId,
    String username,
    String nickname,
    String role,
    String refreshToken) {}
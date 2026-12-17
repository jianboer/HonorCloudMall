package com.honorcloudmall.identity.service;

import com.honorcloudmall.identity.domain.User;

public interface RefreshTokenService {

  record UserSnapshot(Long userId, String username, String role) {}

  String issue(User user);

  UserSnapshot consume(String refreshToken);
}
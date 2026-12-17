package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.identity.service.*;

import com.honorcloudmall.identity.service.RefreshTokenService;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.User;
import java.time.Duration;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {
  private static final String PREFIX = "refresh:";
  private static final Duration TTL = Duration.ofDays(7);

  private final StringRedisTemplate redis;

  public RefreshTokenServiceImpl(StringRedisTemplate redis) {
    this.redis = redis;
  }

  public String issue(User user) {
    String token = UUID.randomUUID().toString().replace("-", "");
    String value = user.getId() + ":" + user.getUsername() + ":" + user.getRole();
    redis.opsForValue().set(PREFIX + token, value, TTL);
    return token;
  }

  public UserSnapshot consume(String refreshToken) {
    if (refreshToken == null || refreshToken.isBlank()) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "refreshToken 无效");
    }
    String raw = redis.opsForValue().get(PREFIX + refreshToken);
    if (raw == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "refreshToken 已过期");
    }
    String[] parts = raw.split(":", 3);
    if (parts.length < 3) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "refreshToken 数据损坏");
    }
    return new UserSnapshot(Long.valueOf(parts[0]), parts[1], parts[2]);
  }

  public record UserSnapshot(Long userId, String username, String role) {}
}
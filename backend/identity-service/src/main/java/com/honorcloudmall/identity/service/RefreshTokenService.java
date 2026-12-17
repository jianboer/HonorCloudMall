package com.honorcloudmall.identity.service;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.identity.domain.User;
import java.time.Duration;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

public interface RefreshTokenService {
  public String issue(User user);
  public UserSnapshot consume(String refreshToken);
  public record UserSnapshot(Long userId, String username, String role);
}

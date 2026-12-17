package com.honorcloudmall.common.redis.impl;

import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RateLimitServiceImpl implements com.honorcloudmall.common.redis.RateLimitService {
  private final StringRedisTemplate redis;

  public RateLimitServiceImpl(StringRedisTemplate redis) {
    this.redis = redis;
  }

  @Override
  public boolean allow(String key, int maxPerWindow, Duration window) {
    Long count = redis.opsForValue().increment("rl:" + key);
    if (count != null && count == 1L) {
      redis.expire("rl:" + key, window);
    }
    return count != null && count <= maxPerWindow;
  }
}
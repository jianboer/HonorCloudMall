package com.honorcloudmall.common.redis;

import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {
  private final StringRedisTemplate redis;

  public RateLimitService(StringRedisTemplate redis) {
    this.redis = redis;
  }

  public boolean allow(String key, int maxPerWindow, Duration window) {
    Long count = redis.opsForValue().increment("rl:" + key);
    if (count != null && count == 1L) {
      redis.expire("rl:" + key, window);
    }
    return count != null && count <= maxPerWindow;
  }
}
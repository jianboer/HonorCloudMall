package com.honorcloudmall.common.redis;

import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class IdempotentService {
  private static final String RESULT_PREFIX = "idem:res:";
  private final StringRedisTemplate redis;

  public IdempotentService(StringRedisTemplate redis) {
    this.redis = redis;
  }

  /** @return true if first request, false if duplicate */
  public boolean accept(String scope, String key, Duration ttl) {
    if (key == null || key.isBlank()) {
      return true;
    }
    String redisKey = "idem:" + scope + ":" + key;
    Boolean ok = redis.opsForValue().setIfAbsent(redisKey, "1", ttl);
    return Boolean.TRUE.equals(ok);
  }

  public void storeResult(String scope, String key, String json, Duration ttl) {
    if (key == null || key.isBlank() || json == null) {
      return;
    }
    redis.opsForValue().set(RESULT_PREFIX + scope + ":" + key, json, ttl);
  }

  public String getStoredResult(String scope, String key) {
    if (key == null || key.isBlank()) {
      return null;
    }
    return redis.opsForValue().get(RESULT_PREFIX + scope + ":" + key);
  }
}
package com.honorcloudmall.common.redis;

import java.time.Duration;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisLockService {
  private final StringRedisTemplate redis;

  public RedisLockService(StringRedisTemplate redis) {
    this.redis = redis;
  }

  public String tryLock(String key, Duration ttl) {
    String token = UUID.randomUUID().toString();
    Boolean ok = redis.opsForValue().setIfAbsent(key, token, ttl);
    return Boolean.TRUE.equals(ok) ? token : null;
  }

  public void unlock(String key, String token) {
    String val = redis.opsForValue().get(key);
    if (token != null && token.equals(val)) {
      redis.delete(key);
    }
  }

  public Long decrementStock(String key) {
    return redis.opsForValue().decrement(key);
  }

  public void initStock(String key, long stock) {
    redis.opsForValue().set(key, String.valueOf(stock));
  }
}
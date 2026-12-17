package com.honorcloudmall.common.redis.impl;

import java.time.Duration;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisLockServiceImpl implements com.honorcloudmall.common.redis.RedisLockService {
  private final StringRedisTemplate redis;

  public RedisLockServiceImpl(StringRedisTemplate redis) {
    this.redis = redis;
  }

  @Override
  public String tryLock(String key, Duration ttl) {
    String token = UUID.randomUUID().toString();
    Boolean ok = redis.opsForValue().setIfAbsent(key, token, ttl);
    return Boolean.TRUE.equals(ok) ? token : null;
  }

  @Override
  public void unlock(String key, String token) {
    String val = redis.opsForValue().get(key);
    if (token != null && token.equals(val)) {
      redis.delete(key);
    }
  }

  @Override
  public Long decrementStock(String key) {
    return redis.opsForValue().decrement(key);
  }

  @Override
  public void initStock(String key, long stock) {
    redis.opsForValue().set(key, String.valueOf(stock));
  }
}
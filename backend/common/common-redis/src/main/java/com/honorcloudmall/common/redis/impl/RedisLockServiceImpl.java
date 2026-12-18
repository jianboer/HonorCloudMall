package com.honorcloudmall.common.redis.impl;

import java.time.Duration;
import java.util.Collections;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class RedisLockServiceImpl implements com.honorcloudmall.common.redis.RedisLockService {
  private static final DefaultRedisScript<Long> UNLOCK_SCRIPT = new DefaultRedisScript<>();

  static {
    UNLOCK_SCRIPT.setResultType(Long.class);
    UNLOCK_SCRIPT.setScriptText(
        "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end");
  }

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
    if (key == null || token == null || token.isBlank()) {
      return;
    }
    redis.execute(UNLOCK_SCRIPT, Collections.singletonList(key), token);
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

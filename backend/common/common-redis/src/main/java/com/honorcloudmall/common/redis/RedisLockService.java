package com.honorcloudmall.common.redis;

import java.time.Duration;

public interface RedisLockService {

  String tryLock(String key, java.time.Duration ttl);

  void unlock(String key, String token);

  Long decrementStock(String key);

  void initStock(String key, long stock);

}

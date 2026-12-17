package com.honorcloudmall.common.redis;

import java.time.Duration;

public interface IdempotentService {

  boolean accept(String scope, String key, java.time.Duration ttl);

  void storeResult(String scope, String key, String json, java.time.Duration ttl);

  String getStoredResult(String scope, String key);

}

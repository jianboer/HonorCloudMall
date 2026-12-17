package com.honorcloudmall.common.redis;

import java.time.Duration;

public interface RateLimitService {

  boolean allow(String key, int maxPerWindow, java.time.Duration window);

}

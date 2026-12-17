package com.honorcloudmall.identity.service.impl;

import com.honorcloudmall.identity.service.*;

import com.honorcloudmall.identity.service.SmsMockService;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class SmsMockServiceImpl implements SmsMockService {
  private static final String PREFIX = "sms:";
  private static final Duration TTL = Duration.ofMinutes(10);
  public static final String MOCK_CODE = "888888";

  private final StringRedisTemplate redis;

  public SmsMockServiceImpl(StringRedisTemplate redis) {
    this.redis = redis;
  }

  public String send(String phone) {
    if (phone == null || phone.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "手机号不能为空");
    }
    redis.opsForValue().set(PREFIX + phone.trim(), MOCK_CODE, TTL);
    return MOCK_CODE;
  }

  public void verify(String phone, String code) {
    if (phone == null || phone.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "手机号不能为空");
    }
    String stored = redis.opsForValue().get(PREFIX + phone.trim());
    if (stored == null || code == null || !stored.equals(code.trim())) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "验证码错误或已过期");
    }
  }
}
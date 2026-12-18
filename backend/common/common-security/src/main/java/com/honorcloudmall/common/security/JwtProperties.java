package com.honorcloudmall.common.security;

import java.nio.charset.StandardCharsets;

/**
 * JWT 配置。secret 必须由环境变量 / 配置中心注入，禁止仓库内默认值。
 */
public class JwtProperties {
  private String secret;
  private long expireSeconds = 86400;

  public String getSecret() {
    requireConfigured();
    return secret;
  }

  public void setSecret(String secret) {
    this.secret = secret;
  }

  public long getExpireSeconds() {
    return expireSeconds;
  }

  public void setExpireSeconds(long expireSeconds) {
    this.expireSeconds = expireSeconds;
  }

  public void requireConfigured() {
    if (secret == null || secret.isBlank()) {
      throw new IllegalStateException(
          "Missing honor.jwt.secret — set env HONOR_JWT_SECRET (no hardcoded default)");
    }
    if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
      throw new IllegalStateException("honor.jwt.secret must be at least 32 bytes");
    }
  }
}

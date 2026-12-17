package com.honorcloudmall.common.security;

public class JwtProperties {
  private String secret = "honorcloudmall-jwt-secret-change-in-production-32chars";
  private long expireSeconds = 86400;

  public String getSecret() {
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
}
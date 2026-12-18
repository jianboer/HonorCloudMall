package com.honorcloudmall.common.core.constants;

public final class ServiceConstants {
  private ServiceConstants() {}

  public static final String HEADER_USER_ID = "X-User-Id";
  public static final String HEADER_USER_ROLE = "X-User-Role";
  public static final String HEADER_USERNAME = "X-Username";
  public static final String HEADER_INTERNAL_TOKEN = "X-Internal-Token";
  public static final String HEADER_AUTHORIZATION = "Authorization";
  public static final String HEADER_IDEMPOTENT_KEY = "X-Idempotent-Key";
  public static final String HEADER_TRACE_ID = "X-Trace-Id";
  public static final String BEARER_PREFIX = "Bearer ";

  public static final String ROLE_BUYER = "BUYER";
  public static final String ROLE_ADMIN = "ADMIN";
  public static final String ROLE_MERCHANT = "MERCHANT";
}
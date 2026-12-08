package com.honorcloudmall.common.core.exception;

public final class ErrorCodes {
  private ErrorCodes() {}

  public static final int BAD_REQUEST = 400;
  public static final int UNAUTHORIZED = 401;
  public static final int FORBIDDEN = 403;
  public static final int NOT_FOUND = 404;
  public static final int CONFLICT = 409;
  public static final int TOO_MANY_REQUESTS = 429;
  public static final int INTERNAL = 500;
}
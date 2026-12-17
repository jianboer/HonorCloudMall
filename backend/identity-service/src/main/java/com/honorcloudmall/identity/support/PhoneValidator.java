package com.honorcloudmall.identity.support;

import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;

public final class PhoneValidator {
  private static final String CN_MOBILE = "^1[3-9]\\d{9}$";

  private PhoneValidator() {}

  public static void requireValid(String phone) {
    if (phone == null || phone.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请输入手机号");
    }
    String trimmed = phone.trim();
    if (!trimmed.matches(CN_MOBILE)) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "手机号格式不正确（须为 11 位大陆手机号）");
    }
  }

  public static void requireValidIfPresent(String phone) {
    if (phone != null && !phone.isBlank()) {
      requireValid(phone);
    }
  }
}
package com.honorcloudmall.common.security;

/**
 * 服务间调用令牌。须由环境变量 HONOR_INTERNAL_TOKEN 注入，禁止仓库默认值。
 */
public class InternalTokenProperties {
  private String token;

  public String getToken() {
    requireConfigured();
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }

  public boolean matches(String provided) {
    if (provided == null || provided.isBlank()) {
      return false;
    }
    try {
      return getToken().equals(provided.trim());
    } catch (IllegalStateException ex) {
      return false;
    }
  }

  public void requireConfigured() {
    if (token == null || token.isBlank()) {
      throw new IllegalStateException(
          "Missing honor.internal.token — set env HONOR_INTERNAL_TOKEN (no hardcoded default)");
    }
  }
}

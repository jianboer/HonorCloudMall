package com.honorcloudmall.common.web;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** 服务间内部调用的共享令牌配置，通过 honor.internal.token 注入，禁止使用默认值。 */
@Component
@ConfigurationProperties(prefix = "honor.internal")
public class InternalTokenProperties {
  private String token = "";

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }
}

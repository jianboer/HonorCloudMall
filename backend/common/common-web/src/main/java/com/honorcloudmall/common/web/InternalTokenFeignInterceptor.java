package com.honorcloudmall.common.web;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;

/** 出站 Feign 调用自动携带内部令牌，供下游 /internal/ 接口校验服务间信任边界。 */
@Component
public class InternalTokenFeignInterceptor implements RequestInterceptor {
  private final InternalTokenProperties properties;

  public InternalTokenFeignInterceptor(InternalTokenProperties properties) {
    this.properties = properties;
  }

  @Override
  public void apply(RequestTemplate template) {
    String token = properties.getToken();
    if (token != null && !token.isBlank()) {
      template.header(ServiceConstants.HEADER_INTERNAL_TOKEN, token);
    }
  }
}

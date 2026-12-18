package com.honorcloudmall.common.web;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.security.InternalTokenProperties;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnClass(RequestInterceptor.class)
public class InternalTokenFeignInterceptor implements RequestInterceptor {
  private final InternalTokenProperties internalTokenProperties;

  public InternalTokenFeignInterceptor(InternalTokenProperties internalTokenProperties) {
    this.internalTokenProperties = internalTokenProperties;
  }

  @Override
  public void apply(RequestTemplate template) {
    template.header(ServiceConstants.HEADER_INTERNAL_TOKEN, internalTokenProperties.getToken());
  }
}

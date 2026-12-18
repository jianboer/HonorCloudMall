package com.honorcloudmall.common.web;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CommonWebMvcConfig implements WebMvcConfigurer {
  private final RoleInterceptor roleInterceptor;
  private final InternalTokenInterceptor internalTokenInterceptor;

  public CommonWebMvcConfig(RoleInterceptor roleInterceptor, InternalTokenInterceptor internalTokenInterceptor) {
    this.roleInterceptor = roleInterceptor;
    this.internalTokenInterceptor = internalTokenInterceptor;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(internalTokenInterceptor).addPathPatterns("/api/**").order(0);
    registry.addInterceptor(roleInterceptor).addPathPatterns("/api/**").order(1);
  }

  @Override
  public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
    for (HttpMessageConverter<?> converter : converters) {
      if (converter instanceof StringHttpMessageConverter stringConverter) {
        stringConverter.setDefaultCharset(StandardCharsets.UTF_8);
      } else if (converter instanceof MappingJackson2HttpMessageConverter jsonConverter) {
        jsonConverter.setDefaultCharset(StandardCharsets.UTF_8);
      }
    }
  }
}

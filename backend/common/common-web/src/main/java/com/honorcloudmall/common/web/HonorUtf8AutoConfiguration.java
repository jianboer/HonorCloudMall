package com.honorcloudmall.common.web;

import jakarta.servlet.Filter;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.web.filter.CharacterEncodingFilter;

/** 强制 Servlet 服务使用 UTF-8，避免 Windows 默认 GBK 导致接口中文乱码。 */
@AutoConfiguration
@ConditionalOnWebApplication(type = Type.SERVLET)
public class HonorUtf8AutoConfiguration {

  @Bean
  public FilterRegistrationBean<Filter> honorUtf8EncodingFilter() {
    CharacterEncodingFilter encodingFilter = new CharacterEncodingFilter();
    encodingFilter.setEncoding(StandardCharsets.UTF_8.name());
    encodingFilter.setForceRequestEncoding(true);
    encodingFilter.setForceResponseEncoding(true);

    FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<>();
    registration.setFilter(encodingFilter);
    registration.addUrlPatterns("/*");
    registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
    registration.setName("honorUtf8EncodingFilter");
    return registration;
  }
}
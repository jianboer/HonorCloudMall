package com.honorcloudmall.search.config;

import com.honorcloudmall.common.security.JwtProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SearchJwtConfig {
  @Bean
  @ConfigurationProperties(prefix = "honor.jwt")
  JwtProperties jwtProperties() {
    return new JwtProperties();
  }
}

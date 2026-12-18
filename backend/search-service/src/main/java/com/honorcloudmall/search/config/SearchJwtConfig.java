package com.honorcloudmall.search.config;

import com.honorcloudmall.common.security.JwtProperties;
import jakarta.annotation.PostConstruct;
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

  @Bean
  JwtSecretStartupValidator jwtSecretStartupValidator(JwtProperties jwtProperties) {
    return new JwtSecretStartupValidator(jwtProperties);
  }

  static final class JwtSecretStartupValidator {
    private final JwtProperties jwtProperties;

    JwtSecretStartupValidator(JwtProperties jwtProperties) {
      this.jwtProperties = jwtProperties;
    }

    @PostConstruct
    void validate() {
      jwtProperties.requireConfigured();
    }
  }
}

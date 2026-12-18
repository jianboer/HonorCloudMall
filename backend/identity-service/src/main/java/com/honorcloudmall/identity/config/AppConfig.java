package com.honorcloudmall.identity.config;

import com.honorcloudmall.common.security.JwtProperties;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AppConfig {
  @Bean
  @ConfigurationProperties(prefix = "honor.jwt")
  JwtProperties jwtProperties() {
    return new JwtProperties();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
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
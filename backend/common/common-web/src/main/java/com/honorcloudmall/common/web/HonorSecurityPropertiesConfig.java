package com.honorcloudmall.common.web;

import com.honorcloudmall.common.security.InternalTokenProperties;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HonorSecurityPropertiesConfig {

  @Bean
  @ConditionalOnMissingBean
  @ConfigurationProperties(prefix = "honor.internal")
  InternalTokenProperties internalTokenProperties() {
    return new InternalTokenProperties();
  }

  @Bean
  SecuritySecretsStartupValidator securitySecretsStartupValidator(
      InternalTokenProperties internalTokenProperties) {
    return new SecuritySecretsStartupValidator(internalTokenProperties);
  }

  static final class SecuritySecretsStartupValidator {
    private final InternalTokenProperties internalTokenProperties;

    SecuritySecretsStartupValidator(InternalTokenProperties internalTokenProperties) {
      this.internalTokenProperties = internalTokenProperties;
    }

    @PostConstruct
    void validate() {
      internalTokenProperties.requireConfigured();
    }
  }
}

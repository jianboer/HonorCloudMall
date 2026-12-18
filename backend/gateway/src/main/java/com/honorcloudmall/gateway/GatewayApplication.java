package com.honorcloudmall.gateway;

import com.honorcloudmall.common.security.InternalTokenProperties;
import com.honorcloudmall.common.security.JwtProperties;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {
  public static void main(String[] args) {
    SpringApplication.run(GatewayApplication.class, args);
  }

  @Bean
  @ConfigurationProperties(prefix = "honor.jwt")
  JwtProperties jwtProperties() {
    return new JwtProperties();
  }

  @Bean
  @ConfigurationProperties(prefix = "honor.internal")
  InternalTokenProperties internalTokenProperties() {
    return new InternalTokenProperties();
  }

  @Bean
  GatewaySecretsValidator gatewaySecretsValidator(
      JwtProperties jwtProperties, InternalTokenProperties internalTokenProperties) {
    return new GatewaySecretsValidator(jwtProperties, internalTokenProperties);
  }

  static final class GatewaySecretsValidator {
    private final JwtProperties jwtProperties;
    private final InternalTokenProperties internalTokenProperties;

    GatewaySecretsValidator(JwtProperties jwtProperties, InternalTokenProperties internalTokenProperties) {
      this.jwtProperties = jwtProperties;
      this.internalTokenProperties = internalTokenProperties;
    }

    @PostConstruct
    void validate() {
      jwtProperties.requireConfigured();
      internalTokenProperties.requireConfigured();
    }
  }
}
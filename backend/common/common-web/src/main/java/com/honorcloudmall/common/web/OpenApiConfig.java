package com.honorcloudmall.common.web;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
  @Bean
  public OpenAPI honorOpenApi() {
    return new OpenAPI().info(new Info()
        .title("HonorCloudMall API")
        .description("B2B2C 微服务商城 HTTP 接口")
        .version("0.6"));
  }
}
package com.honorcloudmall.promotion;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.honorcloudmall.promotion", "com.honorcloudmall.common.web", "com.honorcloudmall.common.redis"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.honorcloudmall.promotion.client")
@EnableScheduling
@MapperScan("com.honorcloudmall.promotion.mapper")
public class PromotionServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(PromotionServiceApplication.class, args);
  }
}
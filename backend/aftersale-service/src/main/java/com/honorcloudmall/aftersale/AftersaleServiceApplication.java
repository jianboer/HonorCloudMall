package com.honorcloudmall.aftersale;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.honorcloudmall.aftersale", "com.honorcloudmall.common.web", "com.honorcloudmall.common.redis"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.honorcloudmall.aftersale.client")
@MapperScan("com.honorcloudmall.aftersale.mapper")
public class AftersaleServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(AftersaleServiceApplication.class, args);
  }
}
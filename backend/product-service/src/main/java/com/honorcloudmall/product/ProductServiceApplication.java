package com.honorcloudmall.product;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.honorcloudmall.product", "com.honorcloudmall.common.web"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.honorcloudmall.product.client")
@EnableAsync
@EnableScheduling
@EnableRabbit
@MapperScan("com.honorcloudmall.product.mapper")
public class ProductServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(ProductServiceApplication.class, args);
  }
}
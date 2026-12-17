package com.honorcloudmall.inventory;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;

@SpringBootApplication(scanBasePackages = {"com.honorcloudmall.inventory", "com.honorcloudmall.common.web"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.honorcloudmall.inventory.client")
@EnableRabbit
@MapperScan("com.honorcloudmall.inventory.mapper")
public class InventoryServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(InventoryServiceApplication.class, args);
  }
}
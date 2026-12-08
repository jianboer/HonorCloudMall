package com.honorcloudmall.trade;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.honorcloudmall.trade", "com.honorcloudmall.common.web"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.honorcloudmall.trade.client")
@EnableScheduling
@MapperScan("com.honorcloudmall.trade.mapper")
public class TradeServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(TradeServiceApplication.class, args);
  }
}
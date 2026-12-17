package com.honorcloudmall.search;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.honorcloudmall.search", "com.honorcloudmall.common.web"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.honorcloudmall.search.client")
@MapperScan("com.honorcloudmall.search.mapper")
public class SearchServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(SearchServiceApplication.class, args);
  }
}
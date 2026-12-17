package com.honorcloudmall.trade.config;

import com.honorcloudmall.common.mq.MqTopics;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TradeMqConfig {
  @Bean
  DirectExchange orderExchange() {
    return new DirectExchange(MqTopics.EXCHANGE_ORDER, true, false);
  }
}
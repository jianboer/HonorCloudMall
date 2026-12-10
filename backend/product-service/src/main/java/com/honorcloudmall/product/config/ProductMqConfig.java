package com.honorcloudmall.product.config;

import com.honorcloudmall.common.mq.MqTopics;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProductMqConfig {
  @Bean
  public Queue deviceRegisterQueue() {
    return new Queue(MqTopics.QUEUE_DEVICE_REGISTER, true);
  }

  @Bean
  public DirectExchange orderExchange() {
    return new DirectExchange(MqTopics.EXCHANGE_ORDER, true, false);
  }

  @Bean
  public Binding deviceRegisterBinding(Queue deviceRegisterQueue, DirectExchange orderExchange) {
    return BindingBuilder.bind(deviceRegisterQueue).to(orderExchange).with(MqTopics.ROUTING_ORDER_COMPLETED);
  }
}
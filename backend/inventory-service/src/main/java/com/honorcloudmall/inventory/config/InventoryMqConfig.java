package com.honorcloudmall.inventory.config;

import com.honorcloudmall.common.mq.MqTopics;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventoryMqConfig {
  @Bean
  Queue inventoryDeductQueue() {
    return new Queue(MqTopics.QUEUE_INVENTORY_DEDUCT, true);
  }

  @Bean
  DirectExchange orderExchange() {
    return new DirectExchange(MqTopics.EXCHANGE_ORDER, true, false);
  }

  @Bean
  Binding inventoryBinding(Queue inventoryDeductQueue, DirectExchange orderExchange) {
    return BindingBuilder.bind(inventoryDeductQueue).to(orderExchange).with(MqTopics.ROUTING_ORDER_PAID);
  }
}
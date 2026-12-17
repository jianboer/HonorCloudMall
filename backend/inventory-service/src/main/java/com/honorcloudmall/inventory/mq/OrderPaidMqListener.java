package com.honorcloudmall.inventory.mq;

import com.honorcloudmall.common.mq.MqTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** 消费 order.paid 异步事件（库存已在支付时同步扣减，此处用于消息链路可观测） */
@Component
@ConditionalOnProperty(name = "honor.inventory.order-paid-listener", havingValue = "true", matchIfMissing = true)
public class OrderPaidMqListener {
  private static final Logger log = LoggerFactory.getLogger(OrderPaidMqListener.class);

  @RabbitListener(queues = MqTopics.QUEUE_INVENTORY_DEDUCT)
  public void onOrderPaid(String orderNo) {
    log.info("Received order.paid event, orderNo={}", orderNo);
  }
}
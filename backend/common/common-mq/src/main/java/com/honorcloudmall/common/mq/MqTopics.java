package com.honorcloudmall.common.mq;

public final class MqTopics {
  private MqTopics() {}

  public static final String EXCHANGE_ORDER = "honor.order.exchange";
  public static final String ROUTING_ORDER_PAID = "order.paid";
  public static final String QUEUE_INVENTORY_DEDUCT = "honor.inventory.deduct";
}
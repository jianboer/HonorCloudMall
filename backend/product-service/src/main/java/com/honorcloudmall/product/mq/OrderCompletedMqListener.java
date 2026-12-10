package com.honorcloudmall.product.mq;

import com.honorcloudmall.common.mq.MqTopics;
import com.honorcloudmall.product.service.DeviceWarrantyService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderCompletedMqListener {
  private final DeviceWarrantyService deviceWarrantyService;

  public OrderCompletedMqListener(DeviceWarrantyService deviceWarrantyService) {
    this.deviceWarrantyService = deviceWarrantyService;
  }

  @RabbitListener(queues = MqTopics.QUEUE_DEVICE_REGISTER)
  public void onMessage(String payload) {
    if (payload == null || !payload.contains(":")) {
      return;
    }
    String[] parts = payload.split(":", 3);
    Long orderId = Long.valueOf(parts[0]);
    Long userId = Long.valueOf(parts[1]);
    String orderNo = parts.length > 2 ? parts[2] : "";
    deviceWarrantyService.registerFromCompletedOrder(orderId, userId, orderNo);
  }
}
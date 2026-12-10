package com.honorcloudmall.trade.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.constants.OrderStatus;
import com.honorcloudmall.common.mq.MqTopics;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.domain.OutboxMessage;
import com.honorcloudmall.trade.mapper.OrderMapper;
import com.honorcloudmall.trade.mapper.OutboxMessageMapper;
import com.honorcloudmall.trade.service.PayPostTaskService;
import com.honorcloudmall.trade.service.PlatformSettingService;
import com.honorcloudmall.trade.service.TradeOrderService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderMaintenanceJob {
  private static final int MAX_OUTBOX_RETRY = 5;

  private final OrderMapper orderMapper;
  private final TradeOrderService tradeOrderService;
  private final OutboxMessageMapper outboxMapper;
  private final RabbitTemplate rabbitTemplate;
  private final PayPostTaskService payPostTaskService;
  private final PlatformSettingService platformSettingService;

  public OrderMaintenanceJob(
      OrderMapper orderMapper,
      TradeOrderService tradeOrderService,
      OutboxMessageMapper outboxMapper,
      RabbitTemplate rabbitTemplate,
      PayPostTaskService payPostTaskService,
      PlatformSettingService platformSettingService) {
    this.orderMapper = orderMapper;
    this.tradeOrderService = tradeOrderService;
    this.outboxMapper = outboxMapper;
    this.rabbitTemplate = rabbitTemplate;
    this.payPostTaskService = payPostTaskService;
    this.platformSettingService = platformSettingService;
  }

  @Scheduled(fixedDelay = 60_000)
  public void cancelExpiredOrders() {
    List<Order> expired = orderMapper.selectList(new LambdaQueryWrapper<Order>()
        .eq(Order::getStatus, OrderStatus.CREATED)
        .lt(Order::getExpireAt, LocalDateTime.now()));
    for (Order order : expired) {
      tradeOrderService.systemCancel(order.getId());
    }
  }

  @Scheduled(fixedDelay = 120_000)
  public void autoConfirmShippedOrders() {
    int days = platformSettingService.getInt("order_auto_confirm_days", 7);
    LocalDateTime shippedBefore = LocalDateTime.now().minusDays(days);
    List<Order> stale = orderMapper.selectList(new LambdaQueryWrapper<Order>()
        .eq(Order::getStatus, OrderStatus.SHIPPED)
        .isNotNull(Order::getShippedAt)
        .lt(Order::getShippedAt, shippedBefore)
        .last("LIMIT 100"));
    for (Order order : stale) {
      tradeOrderService.systemConfirmReceive(order.getId());
    }
  }

  @Scheduled(fixedDelay = 20_000)
  public void retryPayPostTasks() {
    payPostTaskService.processPendingBatch();
  }

  @Scheduled(fixedDelay = 30_000)
  public void dispatchOutbox() {
    List<OutboxMessage> pending = outboxMapper.selectList(new LambdaQueryWrapper<OutboxMessage>()
        .eq(OutboxMessage::getStatus, "PENDING")
        .last("LIMIT 50"));
    for (OutboxMessage msg : pending) {
      try {
        rabbitTemplate.convertAndSend(MqTopics.EXCHANGE_ORDER, msg.getTopic(), msg.getPayload());
        msg.setStatus("SENT");
        msg.setSentAt(LocalDateTime.now());
        msg.setLastError(null);
        outboxMapper.updateById(msg);
      } catch (Exception ex) {
        int retry = msg.getRetryCount() == null ? 0 : msg.getRetryCount();
        retry++;
        msg.setRetryCount(retry);
        msg.setLastError(ex.getMessage());
        if (retry >= MAX_OUTBOX_RETRY) {
          msg.setStatus("DEAD");
        }
        outboxMapper.updateById(msg);
      }
    }
  }
}
# 混沌演练（课设演示）

在本地已启动网关 `8080` 与各微服务的前提下，可手动验证熔断、补偿与限流。

## 1. Feign 熔断与 Fallback

1. 停止 `promotion-service`（或 `inventory-service`）。
2. 买家下单：应看到明确业务错误（如「营销服务暂不可用」），而非长时间挂起。
3. 恢复服务后重试下单应成功。

## 2. 支付后补偿（pay_post_tasks）

1. 下单并支付一笔带发票抬头的订单。
2. 停止 `product-service`，在支付瞬间可能使销量更新失败；或停止 `identity-service` 使积分发放失败。
3. 管理端 **Outbox → 支付后补偿** 查看 `PENDING`/`DEAD` 任务。
4. 恢复下游服务后等待定时任务（约 20s），或点「重试」/「批量重试 DEAD」。

## 3. Outbox 死信

1. 停止 RabbitMQ 或 `trade-service` 消费者相关链路，使 `outbox_messages` 重试至 `DEAD`。
2. 恢复 MQ 后，管理端 Outbox 页「重发」或「批量重试 DEAD」。

## 4. 网关限流

用脚本或 `k6` 对同一 IP 短时间大量请求 `GET /api/products/search?q=test`：

- 超过约 400 次/分钟应返回 HTTP 429。

## 5. 下单 Redis 锁

用两个终端同时对同一账号并发「提交订单」（不同幂等键），其中一个应提示「正在创建订单，请稍候」。
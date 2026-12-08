# 工程化能力说明（tyf 分支）

## 基础设施依赖

- **Redis**：分布式锁、幂等键、限流计数（网关秒杀、登录）。
- **RabbitMQ**：订单支付后发 `order.paid` 事件；**Outbox** 表由定时任务补偿发送。
- **MySQL**：`migrate-v0.5.sql` 增加运费/积分/超时、履约单、通知、优惠券领取记录等。

## 模块一览

| 能力 | 位置 |
|------|------|
| 雪花订单号 | `common-core` → `SnowflakeIdGenerator` |
| Redis 锁 / 幂等 / 限流 | `common-redis` |
| 链路 TraceId | `common-web` → `TraceIdFilter` |
| 下单运费 + 积分抵扣 + 30 分钟超时 | `trade-service` → `TradeOrderService` |
| 多店铺履约发货 | `order_fulfillments` + `merchantShip` |
| 支付幂等 + 模拟回调 | `X-Idempotent-Key` + `/api/trade/payments/mock/callback` |
| 秒杀 Redis 库存 | `promotion-service` → `SeckillService` |
| 登录限流 | `identity-service` → `AuthService` |
| 用户通知 | `identity-service` → `/api/users/notifications` |
| 优惠券领取 | `POST /api/promotions/coupons/{code}/claim` |
| 网关秒杀限流 | `RateLimitGlobalFilter` |
| 库存扣减重试 | `inventory-service` 乐观锁冲突最多 3 次 |
| 商品本地上传 | `POST /api/products/upload` |

## 前端（buyer-web）

- 购物车展示失效行；结算支持积分与幂等请求头。
- 消息中心页拉取 `/users/notifications`。

## CI

GitHub Actions：后端 `mvn -DskipTests package`，买家端 `npm ci && npm run build`（见 `.github/workflows/ci.yml`）。
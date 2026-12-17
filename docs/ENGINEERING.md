# 工程化能力说明（tyf 分支）

## 分层约定（Mapper / Service）

- **Service**：一律 `XxxService` 接口 + `service/impl/XxxServiceImpl`（`@Service`）；控制器只依赖接口。
- **Mapper**：接口可继续 `extends BaseMapper`；自定义查询写在接口方法 + `src/main/resources/mapper/*Mapper.xml`（`resultMap` + SQL）。
- **配置**：各业务服务 `application.yml` 配置 `mybatis-plus.mapper-locations: classpath*:/mapper/**/*.xml` 与 `type-aliases-package`。
- 业务层不再使用 `LambdaQueryWrapper` / `UpdateWrapper` 拼查询。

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

## 前端接入

| 端 | 能力 |
|----|------|
| **buyer-web** | 购物车失效行、积分结算、规格选择、优惠券领取、秒杀幂等、订单支付/运费/积分列、消息中心 |
| **admin-web** | 看板待支付统计、订单运费/积分/截止列、营销页展示进行中秒杀 |
| **merchant-web** | 多店部分发货（PAID/SHIPPED 可点发货）、商品封面上传、订单扩展列 |
| **miniapp** | `cart/details` 结算、积分、幂等支付、消息页、个人中心积分 |

## v1.7 鲁棒性全集

- **Feign Fallback**：`trade` 全客户端；`aftersale` / `promotion` / `inventory` 主要 Feign + Resilience4j 熔断。
- **补偿任务扩展**：`pay_post_tasks` 新增 `COUPON_MARK`（下单券核销失败）、`INVOICE_PENDING`（支付后发票登记失败）。
- **幂等收紧**：模拟支付回调、商家/管理端发货、积分商城兑换须 `X-Idempotent-Key`。
- **下单防并发**：`createFromCart` 按 `userId` Redis 锁（`trade:create-lock:{userId}`）。
- **网关限流**：全 `/api/**` 每 IP 400/min；已登录用户 JWT 解析后 800/min（叠加原登录/秒杀/下单规则）。
- **运维看板**：`GET /api/trade/admin/robustness-stats`；`POST .../outbox/retry-dead`、`.../pay-post-tasks/retry-dead`；管理端 Outbox 页批量重试。
- **HikariCP**：各业务服务 `application.yml` 连接池参数。
- **混沌演练说明**：`deploy/scripts/chaos-demo.md`（停服 + 补偿重试验证步骤）。

## v1.6 扩展合集

- **Refresh Token**：登录/注册返回 `refreshToken`（Redis 7 天）；`POST /api/auth/refresh`。
- **短信 Mock**：`POST /api/auth/sms/send`；重置密码可带 `phone`+`smsCode`（演示码 `888888`）。
- **购物车合并**：`offline_cart` + `POST /api/trade/cart/merge`。
- **管理审计**：网关记录 `/admin/` 写操作 → `admin_audit_logs`；`GET /api/users/admin/audit-logs`。
- **网关健康聚合**：`GET /api/admin/health`（需 ADMIN）。
- **售后时间轴**：`after_sale_status_logs`；`GET /api/aftersale/requests/{id}/timeline`。
- **幂等扩展**：售后申请、领券、钱包充值须/建议 `X-Idempotent-Key`。
- **商家**：订单 CSV 导出、本店低库存 `GET /api/inventory/merchant/low-stock`。
- **积分商城**：`points_redeem_items`；`GET/POST /api/promotions/points-mall/**`。
- **Feign 熔断**：`InventoryClient` fallback + `spring.cloud.openfeign.circuitbreaker`。
- **压测脚本**：`deploy/scripts/k6-smoke.js`。

## v1.6.1 前端续期与小程序发票

- **买家/管理/商家** `api.js`：401 时用 `refresh_token` 自动 `POST /api/auth/refresh` 并重试请求。
- **小程序**：`utils/request.js` 同样逻辑；**我的发票**页（列表 + 申请）；登录保存 `refresh_token`。

未纳入（仍作文档演进）：Seata、Elasticsearch 生产集群、真实支付/物流。

## v1.8 mall 架构对齐

- **search-service (:8087)**：`honor_search.search_products` 索引库；`GET /api/search/products`；`POST /api/search/admin/import-all`（对标 mall-search）。
- **Portal 门面**：网关 `/api/portal/**` → 各服务 `/api/**`；JWT 规则与直连一致。
- 模块对照见 [ARCHITECTURE.md](ARCHITECTURE.md)。

## v1.5 运营与补偿

- **低库存明细页**：管理端库存 →「低库存明细」Tab；看板统计可跳转 `?tab=low`。
- **券有效期创建**：营销页新建券可设 `startTime`/`endTime`。
- **支付后补偿**：表 `pay_post_tasks`（`migrate-v0.9.sql`）；销量/积分失败入队，20s 定时重试；`GET /api/trade/admin/pay-post-tasks`。

## v1.4 运营工具

- **订单导出**：`GET /api/trade/admin/orders/export`；管理端订单页「导出 CSV」。
- **优惠券有效期**：领取/核销校验 `startTime`/`endTime`；定时任务每 5 分钟将过期券 `status=0`；我的券展示 `EXPIRED`。
- **低库存预警**：`GET /api/inventory/admin/low-stock`、`/count`；管理看板展示 SKU 可用库存 &lt; 10 数量。

## v1.3 鲁棒性加固

- **Feign 超时**：`trade` / `aftersale` / `promotion` / `product` 默认 `connect 3s` / `read 8s`。
- **全局异常**：`FeignException` / `RetryableException` 友好文案；未捕获异常不再透出堆栈信息。
- **网关限流**：登录 `POST /api/auth/login`、下单/支付/直购、秒杀 claim（按 IP，含 `X-Forwarded-For`）。
- **支付补偿**：余额支付后若库存扣减失败，自动调用钱包退款。
- **幂等强制**：下单与支付须 `X-Idempotent-Key`（空键拒绝）。
- **购物车**：单 SKU 数量上限 99。
- **售后通知**：审核通过/拒绝、退款完成写入用户消息中心（失败不阻塞主流程）。

## 后续可增强（未实现，课设可 Mock）

| 类型 | 建议 |
|------|------|
| 功能 | 订单 CSV 导出、优惠券定时过期、购物车合并登录、ES 商品搜索、Refresh Token、真实支付/物流对接 |
| 鲁棒性 | Sentinel/Resilience4j 熔断、网关聚合健康页、幂等键全链路必填、支付后销量/积分失败补偿任务、分布式事务（Seata）或完整 Saga |

## v1.2 门户与分页

- **商家订单**、**管理端售后** 列表分页。
- **统一门户** `Dockerfile.portal` + `docker-compose.portal.yml`：`8088` 端口，`/`、`/admin/`、`/merchant/`。

## v1.1 售后与部署

- 售后申请前调用 `POST /api/trade/internal/aftersale-eligibility`；禁止待支付/已取消/已退款订单；同单进行中售后不可重复。
- 买家/管理端订单列表 **分页** `PageResult`（`page`/`size`）。
- 前端 **Dockerfile + docker-compose.web.yml**：Nginx 托管 SPA 并代理 API。

## v1.0 交易与评价闭环

- **购后评价**：商品服务 Feign 调用 `POST /api/trade/internal/purchased-check`；同一用户单商品仅评一次。
- **收货地址**：下单未传 `addressId` 时使用默认地址，无地址则拒绝下单。
- **立即购买**：买家端弹窗选择地址；个人中心修改密码。

## v0.9 体验与修复

- 商家评价列表按 **本店商品** 过滤；回复校验店铺归属。
- 订单详情页：取消/确认收货/售后/补开发票/状态流水/物流入口。
- 商品详情：SKU **库存**（公开 `GET /api/inventory/{skuId}`）、晒图评价与商家回复展示。

## v0.8 运营扩展

- **发票**：支付时自动登记待开票；买家申请 / 管理端开具。
- **物流地图**：轨迹节点带经纬度，买家端 SVG 路线示意。
- **会员购买**：银卡/金卡积分或余额升级，`tier_locked` 锁定倍率。
- **领券中心**：券分类、`/coupons/mine/detail` 含使用状态。
- **商家数据中心**：`/api/merchant/orders/stats` 成交额与待发货。

## v0.7 电商扩展

- **余额钱包**：充值 Mock、`WALLET` 支付、退款回余额。
- **满减**：`full_reduction_rules`，下单自动叠满减；**满 99 包邮**。
- **立即购买**：`POST /api/trade/orders/direct`。
- **店铺关注 / 浏览足迹 / 搜索历史**。
- **评价晒图字段 + 商家回复**；`POST /api/merchant/reviews/{id}/reply`。
- **忘记密码** Mock：`POST /api/auth/reset-password`。
- 买家端：钱包、收藏、足迹、售后列表、订单详情（选支付方式）。

## v0.6 增量

- **售后退款**：`aftersale-service` Feign 调 `trade/internal/aftersale-refund`（回库存、退积分、扣回赠送积分）。
- **券核销**：下单前须已领取；支付前 `mark-used`。
- **幂等增强**：重复下单返回已存 `orderId` 详情。
- **Outbox**：失败重试 5 次 → `DEAD`；`GET /api/trade/admin/outbox` + 重发。
- **物流 Mock**：`GET /api/trade/orders/{id}/logistics`。
- **商家履约**：`GET /api/merchant/orders/{id}/fulfillments`。
- **搜索历史**：`GET /api/products/search/history`。
- **全员通知**：`POST /api/users/admin/notifications/broadcast`。
- **可观测**：`management.endpoints`、springdoc（随 common-web 引入的服务）。
- **网关 TraceId**：`TraceIdGlobalFilter` 透传 `X-Trace-Id`。

## CI

GitHub Actions：后端 `mvn -DskipTests package`，买家端 `npm ci && npm run build`（见 `.github/workflows/ci.yml`）。
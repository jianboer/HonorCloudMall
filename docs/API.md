# HonorCloudMall API 概览

网关：`http://localhost:8080`  
统一响应：`{ "code": 0, "message": "success", "data": ... }`

**Portal 门面**：买家接口可改用 `/api/portal/...`（网关重写为 `/api/...`，与 [macrozheng/mall-portal](https://github.com/macrozheng/mall) 同角色）。例：`/api/portal/products` ≡ `/api/products`。

## 搜索（search-service，对标 mall-search）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/search/products` | 综合搜索；`sort` 0相关 1新品 2销量 3价升 4价降 |
| GET | `/api/search/products/simple` | 简单关键词搜索 |
| POST | `/api/search/admin/import-all` | 全量重建索引（ADMIN） |
| POST | `/api/search/assistant/ask` | 单次导购（无 Skill 持久化） |
| POST | `/api/search/agent/chat` | 导购 Agent 对话（登录后叠加 Skill） |
| GET | `/api/search/agent/templates` | Skill 模板列表 |
| GET/POST | `/api/search/agent/profile` | Agent 画像（须登录） |
| GET/POST | `/api/search/agent/skills` | 保存/列出 Skill（须登录） |
| DELETE | `/api/search/agent/skills?id=` | 删除 Skill |
| POST | `/api/search/agent/skills/learn` | 从本轮对话学习为 Skill |
| GET | `/api/search/agent/tools` | Agent 可调用的工具目录 |
| GET/POST | `/api/search/agent/permissions` | 按工具开关 Agent 权限（须登录） |
| POST | `/api/search/agent/run` | 工具型 Agent（搜购下单，须登录 + OpenAI） |
| GET/POST | `/api/search/agent/merchant/*` | 商家 Agent（须 MERCHANT 登录 + OpenAI） |
| GET/POST | `/api/search/agent/platform/*` | 平台 Agent（须 ADMIN + OpenAI） |

详见 [SHOPPING_AGENT.md](./SHOPPING_AGENT.md)。

## 请求头（工程化）

| 头 | 说明 |
|----|------|
| `Authorization` | `Bearer <JWT>`（除公开 GET 外必填） |
| `X-Idempotent-Key` | 下单 / 支付 / 秒杀抢购 / 模拟支付回调幂等（建议 UUID） |
| `X-Trace-Id` | 可选；未传时服务端生成并在响应头回写 |

## 身份认证

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/register` | 注册 |
| POST | `/api/auth/login` | 登录（用户名维度限流） |
| POST | `/api/auth/reset-password` | 忘记密码（Mock，body: username, newPassword） |

## 用户

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/users/me` | 个人资料 |
| PUT | `/api/users/me` | 更新资料 |
| PUT | `/api/users/me/password` | 修改密码 |
| GET | `/api/users/me/menus?scope=PLATFORM\|MERCHANT` | 当前角色可见菜单（动态侧边栏） |
| CRUD | `/api/users/addresses` | 收货地址 |
| GET/POST/DELETE | `/api/users/favorites/{productId}` | 收藏 |
| GET | `/api/users/points` | 积分余额 |
| GET | `/api/users/points/ledger` | 积分流水 |
| GET | `/api/users/points/tier-plans` | 会员套餐（公开） |
| POST | `/api/users/points/upgrade-tier` | 升级 body `{ tier, payType: POINTS\|WALLET }`；须 `X-Idempotent-Key`；银卡付费后可**补差价**升金卡 |
| GET | `/api/users/notifications` | 消息列表 |
| POST | `/api/users/notifications/{id}/read` | 标为已读 |
| POST | `/api/users/notifications/internal` | 服务间写入通知（免 JWT） |
| GET | `/api/users/wallet` | 余额 |
| POST | `/api/users/wallet/recharge` | Mock 充值 body `{ amount }` |

## 首页与品牌（参考 mall-portal）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/home/content` | 首页聚合：轮播、推荐品牌、人气/新品/精选商品、专题 |
| GET | `/api/home/hot-products` | 人气推荐商品 |
| GET | `/api/home/new-products` | 新品推荐 |
| GET | `/api/home/recommend-products` | 编辑推荐 |
| GET | `/api/home/subjects` | 专题列表 |
| GET | `/api/home/subjects/{id}` | 专题详情含商品 |
| GET | `/api/home/preference-areas` | 优选专区及关联商品（公开） |
| GET/POST/DELETE | `/api/home/preference-areas/admin` | 管理端优选专区 CRUD |
| GET | `/api/brands/recommend` | 首页推荐品牌 |
| GET | `/api/brands/{id}` | 品牌详情 |
| GET | `/api/brands/{id}/products` | 品牌下商品分页 |
| GET | `/api/brands/followed` | 我关注的品牌（登录） |
| POST/DELETE | `/api/brands/{id}/follow` | 关注 / 取消关注 |
| GET | `/api/aftersale/return-reasons` | 售后原因字典（公开） |

## 商品

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/products` | 分页列表（`sort` 支持 `sales` / `new` / `price_asc` / `price_desc`） |
| GET | `/api/products/{id}` | 详情（含 SKU 列表） |
| GET | `/api/products/skus/{skuId}` | SKU 信息 |
| GET | `/api/products/banners` | 平台轮播 |
| GET/POST | `/api/products/{id}/reviews` | 评价 |
| POST | `/api/products/upload` | 本地上传（multipart `file`）→ 返回 `/uploads/...` |
| GET | `/api/products/search/history` | 登录用户搜索历史 |
| GET | `/api/products/footprints` | 浏览足迹（商品列表） |
| GET | `/api/products/alerts/mine` | 我的到货/降价提醒 |
| POST | `/api/products/alerts/{productId}` | 订阅 body `{ alertType: ARRIVAL\|PRICE_DROP, targetPrice? }` |
| DELETE | `/api/products/alerts/{productId}/{alertType}` | 取消提醒 |

## 店铺社交

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/shops/{shopId}/follow` | 关注店铺 |
| DELETE | `/api/shops/{shopId}/follow` | 取消关注 |
| GET | `/api/shops/followed` | 已关注店铺列表 |

## 营销

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/promotions/coupons` | 可领优惠券列表（公开） |
| GET | `/api/promotions/coupons/mine` | 我已领取的券 |
| GET | `/api/promotions/coupons/mine/detail` | 券包（含 USED/UNUSED） |
| POST | `/api/promotions/coupons/{code}/claim` | 领取优惠券 |
| POST | `/api/promotions/coupons/apply` | 试算优惠（body: code, orderAmount） |
| POST | `/api/promotions/coupons/admin/save` | 管理端新建券（可选 `startTime`/`endTime`） |
| GET | `/api/promotions/seckill/ongoing` | 进行中秒杀（公开） |
| POST | `/api/promotions/seckill/{id}/claim` | 抢购名额（须登录；Redis 库存 + 幂等） |
| POST | `/api/trade/orders/seckill` | 核销资格并创建秒杀价订单 body `{ seckillActivityId, addressId? }` |
| POST | `/api/promotions/flash/items/{itemId}/claim` | 抢占限时购名额（须登录） |
| POST | `/api/trade/orders/flash` | 核销资格并创建限时购订单 body `{ flashItemId, addressId? }` |
| POST | `/api/promotions/seckill/admin/save` | 管理端发布秒杀 |
| GET | `/api/promotions/flash/ongoing` | 进行中限时购（公开） |
| POST | `/api/promotions/flash/admin/save` | 管理端发布限时购 |
| GET | `/api/promotions/full-reduction/rules` | 满减规则（公开） |
| POST | `/api/promotions/full-reduction/admin/save` | 管理端新增满减 |
| GET | `/api/promotions/group-buy/ongoing` | 进行中拼团（公开） |
| GET | `/api/promotions/group-buy/teams/code/{shareCode}` | 分享口令查团（公开） |
| POST | `/api/promotions/group-buy/activities/{id}/open` | 开团 |
| POST | `/api/promotions/group-buy/teams/{teamId}/join` | 参团 |
| POST | `/api/trade/orders/group-buy` | 成团后下单 body `{ teamId, addressId }` |

## 交易（买家）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST/PUT/DELETE/GET | `/api/trade/cart` | 购物车 CRUD |
| GET | `/api/trade/cart/details` | 明细（含 `valid` / `invalidReason`） |
| GET | `/api/trade/cart/count` | 件数 |
| POST | `/api/trade/cart/preview` | 运费试算（body 同下单，含 `skuIds` 部分结算） |
| POST | `/api/trade/orders` | 下单：body `{ couponCode, addressId, remark, pointsToUse, invoiceTitle, invoiceTaxNo }` |
| POST | `/api/trade/orders/direct` | 立即购买 body `{ skuId, quantity, ... }` |
| POST | `/api/trade/orders/{id}/pay` | 支付；query `payChannel=MOCK\|WALLET` |
| POST | `/api/trade/orders/{id}/cancel` | 取消（未支付退还积分） |
| POST | `/api/trade/orders/{id}/confirm` | 确认收货 |
| GET | `/api/trade/orders` | 分页列表（`status`, `keyword`, `page`, `size`）→ `PageResult` |
| GET | `/api/trade/orders/{id}` | 详情 |
| GET | `/api/trade/orders/{id}/logs` | 状态流水 |
| GET | `/api/trade/orders/{id}/logistics` | 物流轨迹（含经纬度） |
| GET/POST | `/api/trade/invoices` | 发票列表 / 申请开票 |
| POST | `/api/trade/payments/mock/callback` | 模拟支付回调 body `{ "orderNo": "O..." }` |
| GET | `/api/trade/settings/return-address` | 平台退货地址（公开，售后页展示） |
| POST | `/api/trade/settings/admin/return-address` | 管理端更新退货地址 body `{ "value": "..." }` |
| GET | `/api/trade/settings/order-auto-confirm-days` | 发货后自动确认收货天数（默认 7） |
| POST | `/api/trade/settings/admin/order-auto-confirm-days` | 管理端配置 body `{ "value": "7" }` |

订单字段补充：`shippingFee`、`pointsUsed`、`expireAt`（未支付超时自动取消）。

## 商家

| 方法 | 路径 | 说明 |
|------|------|------|
| CRUD | `/api/merchant/products` | 本店商品（发布为待审核） |
| GET/POST | `/api/merchant/banners` | 店铺轮播 |
| GET | `/api/merchant/orders` | 含本店商品的订单 |
| POST | `/api/merchant/orders/{id}/ship` | 本店履约发货（多店铺订单可分部发货） |
| GET | `/api/merchant/orders/stats` | 商家数据中心 |
| GET | `/api/merchant/reviews` | 本店相关评价 |
| POST | `/api/merchant/reviews/{reviewId}/reply` | 商家回复评价 |

## 认证扩展（v1.6）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/refresh` | 使用 `refreshToken` 换取新 JWT |
| POST | `/api/auth/sms/send` | 发送短信验证码 Mock（返回 `mockCode`） |
| GET | `/api/admin/health` | 网关聚合各服务健康（ADMIN） |
| GET | `/api/users/admin/audit-logs` | 管理操作审计 |
| POST | `/api/trade/cart/merge` | 登录后合并离线购物车 |
| GET | `/api/promotions/points-mall/items` | 积分商城列表 |
| POST | `/api/promotions/points-mall/items/{id}/redeem` | 积分兑换券 |

## 管理端（ADMIN）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/trade/admin/stats` | 订单统计（含待支付 `createdCount`） |
| GET | `/api/trade/admin/invoices` | 发票列表 |
| POST | `/api/trade/admin/invoices/{id}/issue` | 开具发票 |
| GET | `/api/trade/admin/orders` | 订单分页列表 |
| GET | `/api/trade/admin/orders/export` | 订单 CSV 导出（`status`/`limit`≤5000，UTF-8 BOM） |
| GET | `/api/trade/admin/pay-post-tasks` | 支付后销量/积分补偿任务（待处理/死信） |
| POST | `/api/trade/admin/pay-post-tasks/{id}/retry` | 手动重试补偿任务 |
| GET | `/api/merchant/orders` | 商家本店订单分页 |
| POST | `/api/trade/admin/orders/{id}/ship` | 整单发货 |
| GET | `/api/aftersale/admin/requests` | 售后列表 |
| GET | `/api/users/admin/list` | 用户列表 |
| POST | `/api/users/admin` | 创建买家/商家账号（ADMIN，body：username、password、role） |
| RBAC | `/api/users/admin/rbac/**` | 角色 / 菜单 / 授权 |
| 商品审核 | `/api/products/admin/**` | 待审商品、分类等 |

## 库存 / 售后

| 方法 | 路径 | 说明 |
|------|------|------|
| GET/POST | `/api/inventory/**` | 查询 / 扣减 / 调整 |
| GET | `/api/inventory/admin/low-stock` | 低库存 SKU 列表（管理员） |
| GET | `/api/inventory/admin/low-stock/count` | 低库存 SKU 数量 |
| POST | `/api/aftersale/requests` | 买家售后申请 |
| POST | `/api/aftersale/consults` | 买家发起/进入订单客服会话（关联 orderId） |
| GET | `/api/aftersale/consults/mine` | 买家咨询列表 |
| GET | `/api/aftersale/consults/{id}` | 会话详情（含订单/物流快照与消息） |
| POST | `/api/aftersale/consults/{id}/messages` | 买家发送消息 |
| GET | `/api/aftersale/admin/consults` | 平台客服队列（ADMIN） |
| POST | `/api/aftersale/admin/consults/{id}/messages` | 客服回复（触发站内通知） |

订单客服与可选 Chatwoot 旁路说明见 [CHATWOOT_INTEGRATION.md](./CHATWOOT_INTEGRATION.md)。

工程化细节见 [ENGINEERING.md](./ENGINEERING.md)。
# 导购 Agent（search-service）

在「智慧服务 → 导购 Agent」中，将原 AI 导购封装为可持久化偏好的 **Agent**：

- **画像**：`agent_name`、`focus_summary`（购物人设）
- **Skill**：可保存的规则/偏好，检索与大模型解析时自动叠加
- **对话**：`POST /api/search/agent/chat`（未登录时无 Skill，登录后加载）

## Skill 模板

| skillCode | 含义 |
|-----------|------|
| `PRICE_FIRST` | 排序偏价格升序 |
| `SALES_FIRST` | 排序偏销量 |
| `NEW_FIRST` | 偏新品 |
| `BUDGET_CAP` | config.maxPrice 默认预算封顶 |
| `CATEGORY_FOCUS` | config.keyword 默认品类 |
| `CUSTOM` / `CUSTOM_*` | config.note 自然语言偏好（供大模型） |

## API（ buyers 须登录除 chat/templates 外）

| 方法 | 路径 |
|------|------|
| GET | `/api/search/agent/templates` |
| POST | `/api/search/agent/chat` |
| GET/POST | `/api/search/agent/profile` |
| GET/POST | `/api/search/agent/skills` |
| DELETE | `/api/search/agent/skills?id=` |
| POST | `/api/search/agent/skills/learn` body `{ query, parsedFilters }` |
| GET/POST | `/api/search/agent/permissions` |

旧接口 `POST /api/search/assistant/ask` 仍可用（无 Skill）。

## 工具型 Agent（大模型 + Function Calling）

须登录且配置 `OPENAI_API_KEY`（环境变量或 `honor.ai.openai-api-key`）。`POST /api/search/agent/run` 仅暴露用户在 **权限设置** 中开启的工具；未在库中配置时使用目录默认值（浏览/购物车/**购物车下单 / 立即购买 / 模拟支付** 默认开启；秒杀/限时购下单、取消订单等默认关闭）。

`GET/POST /api/search/agent/permissions`：每个工具一项开关，买家端「智慧服务 → 导购 Agent → 权限设置」。

`POST /api/search/agent/run` 由大模型按需调用工具，例如：

| 工具 | 能力 |
|------|------|
| `search_products` / `get_product_detail` / `get_sku_info` | 搜货、详情、SKU |
| `list_scene_bundles` | 场景购套装 |
| `list_flash_deals` / `list_seckill_deals` | 限时购、秒杀场次 |
| `claim_flash_slot` / `claim_seckill_slot` | 领取抢购资格 |
| `list_store_coupons` / `list_my_coupons` / `claim_coupon` | 优惠券 |
| `list_addresses` / `list_cart` / `get_cart_count` | 地址、购物车 |
| `add_to_cart` / `update_cart_item` / `remove_from_cart` | 购物车变更 |
| `preview_cart_order` | 试算 |
| `create_order_from_cart` / `buy_now` / `create_flash_order` / `create_seckill_order` | 下单 |
| `list_orders` / `get_order_detail` / `track_order_logistics` | 查单、物流 |
| `cancel_order` / `confirm_order_receipt` / `pay_order` | 取消、收货、模拟支付 |

`GET /api/search/agent/tools` 返回工具目录。买家端「Agent 执行（可下单）」走该接口。

## 商家 / 平台 Agent（同一套 OpenAI 配置）

| 角色 | API 前缀 | 前端 |
|------|----------|------|
| 商家 | `/api/search/agent/merchant/**` | 商家后台首页「店铺 Agent」 |
| 平台管理员 | `/api/search/agent/platform/**` | 管理后台首页「平台运营 Agent」 |

工具、Skill 模板、System Prompt 与买家端完全隔离；共用 `OpenAiAgentOrchestrator` 与 `honor.ai.openai-*` 配置。

商家工具示例：`list_my_shops`、`get_shop_dashboard`、`list_shop_orders`、`ship_shop_order`（默认关）等。  
平台工具示例：`platform_trade_stats`、`platform_pending_products`、`platform_audit_product`（默认关）、`platform_refund_aftersale`（默认关）等。

## 数据库

- 买家：`shopping_agent_*` — `migrate-v2.2.sql`、`migrate-v2.3.sql`
- 商家：`merchant_agent_*` — `migrate-v2.4.sql`
- 平台：`platform_agent_*` — `migrate-v2.4.sql`
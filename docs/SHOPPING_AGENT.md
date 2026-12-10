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

旧接口 `POST /api/search/assistant/ask` 仍可用（无 Skill）。

## 工具型 Agent（大模型 + Function Calling）

须登录且配置 `OPENAI_API_KEY`。`POST /api/search/agent/run` 由大模型按需调用工具，例如：

| 工具 | 能力 |
|------|------|
| `search_products` | 搜索商品 |
| `get_product_detail` | 商品与 SKU 列表 |
| `list_addresses` / `list_cart` | 地址、购物车 |
| `add_to_cart` / `preview_cart_order` | 加购、试算 |
| `create_order_from_cart` / `buy_now` | 下单 |
| `list_orders` / `pay_order` | 查单、模拟支付 |

`GET /api/search/agent/tools` 返回工具目录。买家端「Agent 执行（可下单）」走该接口。

## 数据库

`honor_search.shopping_agent_profiles` / `shopping_agent_skills` — 见 `migrate-v2.2.sql`。
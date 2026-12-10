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

## 数据库

`honor_search.shopping_agent_profiles` / `shopping_agent_skills` — 见 `migrate-v2.2.sql`。
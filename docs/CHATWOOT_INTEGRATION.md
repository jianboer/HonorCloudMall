# Chatwoot 与 HonorCloudMall 融合说明

## 结论（推荐架构）

[Chatwoot](https://github.com/chatwoot/chatwoot) 是 **Ruby on Rails + PostgreSQL + Redis + Sidekiq** 的独立客服平台，**不适合**把 `chatwoot-develop` 源码直接并入本仓库的 Java 微服务。

课设与演示推荐：

| 层级 | 方案 |
|------|------|
| **商城内（已落地）** | `aftersale-service` 提供 **订单关联客服会话**：买家订单详情「联系客服」、管理端「订单客服」接单，自动展示订单/物流快照，回复走站内通知。 |
| **可选增强** | 另起 Docker 部署 Chatwoot，用 **网站小组件** 或 **Client API** 做全渠道工单；通过 `custom_attributes.order_id` 与商城订单对齐。 |

## 商城内订单客服（原生）

### 数据

- `honor_aftersale.order_consult_threads`：一用户一订单一会话
- `honor_aftersale.order_consult_messages`：买卖对话记录

迁移：新库已写入 `init.sql`；旧库执行 `deploy/mysql/migrate-v1.9.sql`。

### 接口（经网关 `/api`）

| 角色 | 方法 | 路径 |
|------|------|------|
| 买家 | POST | `/aftersale/consults` body: `{ orderId, content?, subject? }` |
| 买家 | GET | `/aftersale/consults/mine` |
| 买家 | GET | `/aftersale/consults/{id}` |
| 买家 | POST | `/aftersale/consults/{id}/messages` |
| 管理 | GET | `/aftersale/admin/consults?status=&page=&size=` |
| 管理 | GET | `/aftersale/admin/consults/{id}` |
| 管理 | POST | `/aftersale/admin/consults/{id}/messages` |
| 管理 | POST | `/aftersale/admin/consults/{id}/status` body: `{ status }` |

订单快照：`trade-service` `GET /api/trade/internal/orders/{orderId}/consult-snapshot?userId=`（Feign 调用）。

### 前端

- 买家：订单详情「联系客服」→ `/consults/:id`；「我的 → 订单客服」列表
- 管理端：侧栏「订单客服」`/consult`（需执行 v1.9 菜单迁移或重新初始化 RBAC）

### 状态

- `WAITING` 待客服回复 → `IN_PROGRESS` 处理中 → `RESOLVED` 已解决 / `CLOSED` 已关闭  
客服回复时会给买家发 **站内通知**（`identity-service`）。

---

## 可选：旁路部署 Chatwoot

若需要 Chatwoot 全功能（多坐席、标签、自动化、Captain AI）：

1. 使用官方镜像单独部署（与本项目 MySQL 分离，Chatwoot 用 PostgreSQL）。
2. 在 Chatwoot 创建 **Website Inbox**，将小组件 JS 嵌入买家端（或仅作运营后台）。
3. 买家打开咨询时，用商城用户 ID / 订单号设置 **Custom Attributes**（Chatwoot API：`contacts` + `conversations`）。
4. 用 **Webhooks** 在消息创建时回调商城 gateway，写入原生 `order_consult_messages` 或仅发站内通知（需自写 `support-bridge` 小服务）。

本仓库 **不强制** 依赖 Chatwoot；原生会话已覆盖「订单 + 物流上下文 + 聊天 + 通知 + 进度」答辩场景。

## 本地 Chatwoot 源码目录

你本地的 `chatwoot-develop` 可单独 `docker compose up` 做体验；与 HonorCloudMall 联调时只需统一 **买家对外域名** 与 **CORS**，不必合并 git 仓库。
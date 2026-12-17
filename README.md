# HonorCloudMall

**拔尖 · 微服务 · B2B2C 商城 · tyf / v1.7**

HonorCloudMall 是一套面向课程与实践的 **B2B2C 微服务电商**参考实现：平台管理员、入驻商家、买家三端协作，配套 API 网关、Nacos 注册发现、分库 MySQL、Redis、RabbitMQ，以及买家 Web、平台管理端、商家端与微信小程序。业务设计对照 `docs/网上商城系统/` 中的需求规格与概要设计（功能覆盖见 [docs/SRS_COVERAGE.md](docs/SRS_COVERAGE.md)；HTTP 路径可与纸质说明书不一致，以 [docs/API.md](docs/API.md) 为准）。

> **说明**：本仓库 **功能最全的开发分支为 `tyf`**（本文档按 `tyf` 能力编写）。`dev` / `main` 可能滞后；答辩或演示请优先 `git checkout tyf`。

---

## 仓库分支

| 分支 | 说明 |
|------|------|
| **tyf** | 持续迭代分支（**推荐克隆与演示**）：v1.4 运营工具 → v1.7 鲁棒性全集 |
| **dev** | 集成分支，便于多人联调（与 `tyf` 合并节奏以远程为准） |
| **main** | 上游模板 / 基线 |

```bash
git clone git@github.com:jianboer/HonorCloudMall.git
cd HonorCloudMall
git checkout tyf
```

---

## 系统概览

```text
  买家 Web / 管理端 / 商家端 / 小程序
                    │
                    ▼
            ┌───────────────┐
            │    Gateway     │  :8080
            │  JWT / 限流    │
            │  TraceId / 审计 │
            └───────┬───────┘
                    │  (Nacos 发现)
    ┌───────────────┼───────────────┬───────────────┐
    ▼               ▼               ▼               ▼
 identity      product        trade         promotion
  :8081         :8082          :8084          :8085
    │               │               │               │
    │          inventory      aftersale      search │
    │            :8083          :8086        :8087 │
    └───────────────┴───────┬───────┴───────────────┘
                            ▼
              MySQL（多库）  Redis  RabbitMQ
```

- **统一入口**：所有前端与小程序请求经 **`http://localhost:8080`**，路径前缀一般为 `/api/...`。
- **服务间调用**：OpenFeign +（`tyf`）Resilience4j 熔断与 Fallback，避免下游宕机时长时间挂起。
- **异步与补偿**：订单支付后通过 **Outbox** 发 MQ；销量/积分/券核销/发票等失败写入 **`pay_post_tasks`** 定时重试。

### 后端服务

| 服务 | 端口 | 典型职责 |
|------|------|----------|
| **gateway** | 8080 | 路由、JWT 鉴权、登录/秒杀/下单限流、管理写操作审计、聚合健康检查 |
| **identity-service** | 8081 | 注册登录、Refresh Token、资料/改密、地址、收藏足迹、积分/会员、钱包、通知 |
| **product-service** | 8082 | 类目树、商品/SKU、店铺/品牌、搜索与热搜、评价、轮播、图片上传 |
| **inventory-service** | 8083 | 库存查询/扣减/回库、乐观锁重试、低库存预警 |
| **trade-service** | 8084 | 购物车、下单/支付、发票、物流 Mock、多店履约、Outbox、支付后补偿任务 |
| **promotion-service** | 8085 | 优惠券、满减、秒杀、积分商城兑换 |
| **aftersale-service** | 8086 | 售后申请/审核、退款驱动交易回滚、状态时间轴 |
| **search-service** | 8087 | 商品搜索索引（对标 mall-search；MySQL 索引，可演进 ES） |

### 共享模块（`backend/common`）

| 模块 | 作用 |
|------|------|
| **common-core** | 统一响应、异常码、订单状态常量、雪花订单号 |
| **common-security** | JWT 签发与解析 |
| **common-web** | TraceId、`@RequireRole`、全局异常（含 Feign 友好文案） |
| **common-redis** | 分布式锁、幂等键、限流计数 |
| **common-mq** | MQ 主题常量等 |

### MySQL 分库（`deploy/mysql/init.sql`）

| 库名 | 服务 |
|------|------|
| `honor_identity` | identity-service |
| `honor_product` | product-service |
| `honor_inventory` | inventory-service |
| `honor_trade` | trade-service |
| `honor_promotion` | promotion-service |
| `honor_aftersale` | aftersale-service |
| `honor_search` | search-service |

架构与 [macrozheng/mall](https://github.com/macrozheng/mall) 模块对照见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。买家 API 除直连 `/api/**` 外，网关提供 **`/api/portal/**`** 门面（与 mall-portal 同角色）。

已有旧库时按 [deploy/README.md](deploy/README.md) 顺序执行增量脚本（含 `migrate-v1.2.sql` 首页运营、`migrate-v1.3.sql` 搜索库）；全新环境只需 `init.sql`。

### 前端应用

| 目录 | 开发端口 | 角色 | 主要能力（tyf） |
|------|----------|------|------------------|
| [frontend/buyer-web](frontend/buyer-web) | 5173 | 买家 | 首页/店铺/购物车/优惠券/秒杀/钱包/会员/积分商城/订单/**订单客服**、发票/物流/售后/401 自动 Refresh |
| [frontend/admin-web](frontend/admin-web) | 5174 | 平台 | 看板与健康聚合、商品/库存/低库存明细、订单 CSV、发货、营销/秒杀、售后、**订单客服**、Outbox 与补偿运维、审计日志 |
| [frontend/merchant-web](frontend/merchant-web) | 5175 | 商家 | 数据中心、商品/轮播/热搜、**本店发货**、订单 CSV、低库存 |
| [frontend/miniapp](frontend/miniapp) | — | 买家 | 购物车结算、支付、消息、发票、Refresh（微信开发者工具） |

开发时 Vite 将 **`/api` 代理到 `http://localhost:8080`**。

---

## 环境要求

| 类别 | 要求 |
|------|------|
| 后端 | **JDK 17**、**Maven 3.9+** |
| 前端 | **Node.js 18+**、npm |
| 基础设施 | **Docker** + Docker Compose（MySQL、Redis、RabbitMQ、Nacos） |
| 可选 | 微信开发者工具（小程序）、Python 3（`deploy/scripts/loadtest.py`）、[k6](https://k6.io/)（`deploy/scripts/k6-*.js`） |

占用端口参考：网关 **8080**、业务 **8081–8086**、Nacos **8848**、前端 **5173–5175**、统一门户 **8088**（见部署文档）。

---

## 快速开始

### 1. 启动基础设施

```bash
cd deploy
chmod +x scripts/start-infra.sh scripts/start-backend.sh
./scripts/start-infra.sh
```

首次会执行 [deploy/mysql/init.sql](deploy/mysql/init.sql) 初始化多库与种子数据。

### 2. 编译并启动后端

```bash
cd backend
mvn -DskipTests package
```

在 Nacos、MySQL、Redis、RabbitMQ 就绪后启动 **7** 个 Spring Boot 应用（6 业务 + 网关）。方式任选：

- IDE 运行各模块 `*Application`
- `deploy/scripts/start-backend.sh` 一键后台拉起
- 单模块：`mvn -pl trade-service spring-boot:run`（详见 [deploy/README.md](deploy/README.md)）

验证：浏览器访问 `http://localhost:8080/api/products?page=1&size=1` 应返回分页 JSON；Nacos 控制台应能看到各 `*-service`。

### 3. 启动前端

```bash
cd frontend/buyer-web && npm install && npm run dev    # :5173
cd frontend/admin-web && npm install && npm run dev    # :5174
cd frontend/merchant-web && npm install && npm run dev  # :5175
```

或使用 `deploy/scripts/start-frontends.sh`（需各目录已 `npm install`）。

### 4. 一键门户 / Docker 前端（可选）

- **单端口三端**：`docker compose -f docker-compose.yml -f docker-compose.portal.yml up -d --build portal` → `http://localhost:8088/`、`/admin/`、`/merchant/`
- **分端口静态构建**：见 [deploy/README.md](deploy/README.md) § Docker 静态前端

更完整的部署、联调顺序与排障见 **[deploy/README.md](deploy/README.md)**。

---

## 默认账号与 Token

`identity-service` **首次启动**写入以下用户（密码均为 **`123456`**）：

| 用户名 | 角色 | 登录端 |
|--------|------|--------|
| **admin** | 平台管理员 | admin-web |
| **buyer1** | 买家 | buyer-web / miniapp |
| **merchant1** | 商家 | merchant-web（种子店铺「荣耀官方旗舰店」） |

| 端 | Access Token（localStorage） | Refresh Token |
|----|------------------------------|---------------|
| buyer-web | `token` | `refresh_token` |
| admin-web | `admin_token` | `admin_refresh_token` |
| merchant-web | `merchant_token` | `merchant_refresh_token` |

登录接口：`POST /api/auth/login`；续期：`POST /api/auth/refresh`（各 Web 端与小程序在 **401** 时自动重试）。

---

## 核心业务流

### 买家

浏览首页（轮播 / 导航 / 热搜）→ 分类或店铺筛选 → 商品详情（SKU、库存、评价）→ 加购 / 立即购买 → 选择地址、优惠券、积分抵扣 → **下单**（须 `X-Idempotent-Key`）→ **Mock / 钱包支付** → 查看物流轨迹 → 确认收货 → 售后（全额/部分）→ 积分商城兑换 / 发票申请。

### 商家

登录商家端 → 数据中心与本店商品 → 发布 SKU、轮播与热搜 → **本店订单发货**（快递公司 + 单号，幂等键）→ 评价回复 → 导出订单 CSV、查看低库存。

### 平台

品牌/店铺/类目运营 → 商品与库存（含低库存明细）→ 订单管理、CSV 导出、发货 → 用户与审计 → 优惠券/满减/秒杀/积分商城配置 → 售后审核 → **Outbox / 支付后补偿** 运维（死信统计与批量重试）。

---

## 功能清单（tyf 摘要）

### 交易与营销

- 购物车（失效行提示、合并离线车、单 SKU ≤ 99）、运费（满 99 包邮）、满减叠加、优惠券领取与核销
- 订单状态机、30 分钟未支付超时、多店铺 **履约单**、状态流水、Mock 物流经纬度
- 余额钱包充值/支付/退款、支付按实付赠送积分、积分抵扣（上限 50%）
- 秒杀（Redis 库存 + 网关限流）、积分商城兑换券

### 售后与发票

- 售后资格校验、进行中单不可重复申请、审核与时间轴
- 退款 Feign 调交易：回库存、退积分、扣回赠送积分、部分/全额
- 支付时发票抬头 → 待开票；买家补开、管理端开具

### 工程化（详见 [docs/ENGINEERING.md](docs/ENGINEERING.md)）

| 主题 | 要点 |
|------|------|
| **幂等** | 下单、支付、支付回调、发货、售后申请、领券、充值、积分兑换等须或建议 `X-Idempotent-Key` |
| **限流** | 网关：全 API IP 400/min；登录用户 JWT 800/min；登录/秒杀/下单额外规则 |
| **熔断** | 主要 Feign 客户端 Fallback + Resilience4j |
| **补偿** | Outbox（MQ 死信重发）；`pay_post_tasks`（销量、积分、券核销、发票登记） |
| **并发** | 下单按 `userId` Redis 锁，避免并发双单 |
| **可观测** | TraceId、Prometheus 端点、管理端 `GET /api/admin/health` |
| **压测 / 混沌** | `deploy/scripts/loadtest.py`（并发/越权/幂等/注入）、`k6-smoke.js` / `k6-concurrency.js` / `k6-robustness.js`、`chaos-demo.md`。远程测法见 [deploy/scripts/LOADTEST.md](deploy/scripts/LOADTEST.md) |

**版本演进**：v1.4 订单 CSV / 券过期 / 低库存 → v1.5 支付后补偿表 → v1.6 Refresh/审计/积分商城 → v1.6.1 前端自动续期与小程序发票 → **v1.7 鲁棒性全集**。

---

## 幂等键用法（前后端）

请求头：**`X-Idempotent-Key`**，值为客户端生成的唯一字符串（Web 端可用 `crypto.randomUUID()`）。

示例（买家下单）：

```bash
curl -X POST http://localhost:8080/api/trade/orders \
  -H "Authorization: Bearer <token>" \
  -H "X-User-Id: 2" \
  -H "X-Idempotent-Key: $(uuidgen)" \
  -H "Content-Type: application/json" \
  -d '{"addressId":1}'
```

重复提交**相同键**时，交易服务返回已创建订单详情而非重复落单。

---

## 管理端运维入口（v1.7）

| 能力 | API / 页面 |
|------|------------|
| 死信统计 | `GET /api/trade/admin/robustness-stats`、看板展示 |
| Outbox 列表/重发 | `GET/POST /api/trade/admin/outbox/**`、admin **Outbox** 菜单 |
| 支付后补偿 | `GET/POST /api/trade/admin/pay-post-tasks/**` |
| 批量重试 DEAD | `POST .../outbox/retry-dead`、`POST .../pay-post-tasks/retry-dead` |
| 服务健康 | `GET /api/admin/health`（需 ADMIN） |

---

## 项目结构

```text
HonorCloudMall/
├── backend/
│   ├── gateway/
│   ├── identity-service/
│   ├── product-service/
│   ├── inventory-service/
│   ├── trade-service/
│   ├── promotion-service/
│   ├── aftersale-service/
│   ├── common/                 # core, web, security, redis, mq
│   ├── pom.xml
│   └── Dockerfile              # 多阶段镜像（可选）
├── frontend/
│   ├── buyer-web/
│   ├── admin-web/
│   ├── merchant-web/
│   └── miniapp/
├── deploy/
│   ├── docker-compose.yml
│   ├── mysql/                  # init.sql + migrate-v*.sql
│   └── scripts/                # 启停、loadtest、k6、chaos-demo.md
├── docs/
│   ├── API.md
│   ├── ENGINEERING.md
│   ├── SRS_COVERAGE.md
│   └── 网上商城系统/
├── .github/workflows/ci.yml    # 后端 package + 买家端 build
└── README.md
```

---

## 技术栈

| 层次 | 技术 |
|------|------|
| 后端 | Java 17、Spring Boot 3.2、Spring Cloud 2023、Spring Cloud Alibaba（Nacos）、MyBatis-Plus、OpenFeign、Resilience4j |
| 安全 | JWT + 角色注解（BUYER / MERCHANT / ADMIN） |
| 数据 | MySQL 分库、Redis、RabbitMQ；HikariCP 连接池（v1.7 各服务已配置） |
| 前端 | Vue 3、Vue Router、Element Plus、Vite |
| 部署 | Docker Compose、Nginx 静态站点 / 统一门户 |

---

## 课设级说明（未实现或简化）

| 项 | 说明 |
|----|------|
| 分布式事务 | 未接入 Seata；跨服务以本地事务 + Feign + 补偿任务为主 |
| 搜索 | MySQL 索引层 + 商品变更实时同步（非 Elasticsearch） |
| 支付 / 短信 | 无真实微信/支付宝/运营商；余额与 MOCK 支付可用；短信演示码 `888888` |
| 物流 | 发货单号真实入库；轨迹按收货城市生成（无快递 100 API） |
| 秒杀 | 抢购资格 + 秒杀价订单闭环 |
| RBAC | 管理端/商家端侧边栏按 `GET /api/users/me/menus` 动态渲染 |

---

## 常见问题

**Q：应拉哪个分支？**  
演示与作业验收请用 **`tyf`**；本文档描述的能力以 `tyf` 为准。

**Q：前端 401？**  
先登录对应端；确认 gateway、identity 已启动。若 Refresh 失败，重新登录。注意各端 token 键名不同（见上表）。

**Q：服务连不上 Nacos / MySQL？**  
先 `docker compose ps` 确认基础设施健康；各服务 `application.yml` 中 Nacos 一般为 `127.0.0.1:8848`。

**Q：merchant1 未绑定店铺？**  
使用全新库或完整执行 `init.sql`，并确保 identity、product 至少各成功启动一次以写入种子。

**Q：支付提示「库存服务不可用」？**  
支付会在 `trade-service` 内 **同步调用 `inventory-service` 扣库存**（与店铺/卖家无关）。请确认 **inventory-service(8083)** 已启动且在 **Nacos** 注册；可执行 `deploy/scripts/check-services.sh`。仅起 gateway+trade+前端而未起 inventory 会出现此错误。详见 `deploy/README.md` 常见问题。

**Q：下单提示「营销/库存服务不可用」？**  
检查对应微服务是否在 Nacos 注册。故意停服务做实验见 `deploy/scripts/chaos-demo.md`。

**Q：Maven 编译失败？**  
在 `backend` 目录执行；父 POM 为 `backend/pom.xml`。CI 命令：`mvn -DskipTests package`。

---

## 文档索引

| 文档 | 内容 |
|------|------|
| [deploy/README.md](deploy/README.md) | 基础设施、启停命令、门户与 Docker 前端 |
| [docs/API.md](docs/API.md) | HTTP 接口摘要 |
| [docs/ENGINEERING.md](docs/ENGINEERING.md) | 幂等/限流/Outbox/补偿/版本变更说明 |
| [docs/SRS_COVERAGE.md](docs/SRS_COVERAGE.md) | 与需求说明书功能对照 |
| [deploy/scripts/LOADTEST.md](deploy/scripts/LOADTEST.md) | 远程并发 / 鲁棒性测试（Python + k6） |
| [deploy/scripts/chaos-demo.md](deploy/scripts/chaos-demo.md) | 停服与补偿演练步骤 |
| `docs/网上商城系统/*.pdf` | 软件需求规格说明书、概要设计说明书 |

---

## CI

GitHub Actions（`.github/workflows/ci.yml`）：后端 `mvn -DskipTests package`，买家端 `npm ci && npm run build`。推送至 `tyf` 时建议保持 CI 绿色。

---

## 许可与课程

本项目为课程微服务商城实践代码，仅供学习与交流使用。
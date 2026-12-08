# HonorCloudMall

拔尖 · 微服务 · 商城 · v4.1

HonorCloudMall 是一套 **B2B2C 微服务电商**参考实现：平台 / 商家 / 买家三端能力，配套网关、注册发现、分库 MySQL、Redis、RabbitMQ，以及买家 Web、平台管理端、商家端与微信小程序骨架。功能设计对照 `docs/网上商城系统/` 中的需求规格与概要设计（详见 [docs/SRS_COVERAGE.md](docs/SRS_COVERAGE.md)，HTTP 路径可与说明书不一致）。

---

## 仓库分支

| 分支 | 说明 |
|------|------|
| **main** | 上游模板 / 基线 |
| **dev** | 集成分支，便于多人联调 |
| **tyf** | 功能开发分支（与 `dev` 同步维护核心实现） |

克隆后常用：

```bash
git checkout dev    # 或 tyf，二者功能实现一致时可任选
```

---

## 系统概览

```text
                    ┌─────────────┐
  买家/商家/管理端  │  Gateway    │ :8080  JWT + 路由
                    └──────┬──────┘
           ┌───────────────┼───────────────┐
           ▼               ▼               ▼
   identity-service  product-service  trade-service  …
        :8081            :8082           :8084
           │               │               │
           └───────────────┴───────────────┘
                           │
              MySQL / Redis / RabbitMQ / Nacos
```

### 后端服务

| 服务 | 端口 | 职责 |
|------|------|------|
| **gateway** | 8080 | Spring Cloud Gateway、JWT 鉴权、跨域 |
| **identity-service** | 8081 | 注册登录、资料、地址、收藏、积分/会员、钱包 |
| **product-service** | 8082 | 类目树、商品/SKU、店铺/品牌、首页导航与热搜、评价、轮播 |
| **inventory-service** | 8083 | SKU 库存查询、扣减、管理端调整 |
| **trade-service** | 8084 | 购物车、下单、余额/Mock 支付、发票、物流轨迹 |
| **promotion-service** | 8085 | 优惠券、满减、秒杀 |
| **aftersale-service** | 8086 | 售后申请、审核、退款登记（含部分退款） |

中间件定义见 [deploy/docker-compose.yml](deploy/docker-compose.yml)。

### 前端应用

| 目录 | 端口 | 访问角色 | 说明 |
|------|------|----------|------|
| [frontend/buyer-web](frontend/buyer-web) | 5173 | 买家 | 首页/店铺/购物车/订单/领券/钱包/会员/发票/物流地图/售后 |
| [frontend/admin-web](frontend/admin-web) | 5174 | 平台管理员 | 商品/库存/订单/用户/营销/售后、平台目录（品牌/店铺/属性） |
| [frontend/merchant-web](frontend/merchant-web) | 5175 | 商家 | 数据中心、商品/订单/轮播/热搜、评价回复 |
| [frontend/miniapp](frontend/miniapp) | — | 买家 | 微信小程序骨架（需开发者工具） |

所有 Web 前端开发时通过 Vite 代理访问 **`http://localhost:8080/api`**（网关）。

---

## 环境要求

- **JDK 17**、**Maven 3.9+**
- **Node.js 18+**、npm（前端）
- **Docker** 与 Docker Compose（MySQL / Redis / RabbitMQ / Nacos）
- （可选）微信开发者工具（小程序）

---

## 快速开始

### 1. 启动基础设施

```bash
cd deploy
chmod +x scripts/start-infra.sh scripts/start-backend.sh
./scripts/start-infra.sh
```

首次启动会执行 [deploy/mysql/init.sql](deploy/mysql/init.sql) 初始化多库表结构。若你曾在旧版本上建过库，可额外执行 [deploy/mysql/migrate-v0.3.sql](deploy/mysql/migrate-v0.3.sql) 做增量字段/表补齐。

### 2. 编译并启动后端

```bash
cd backend
mvn -DskipTests package
```

在 **Nacos、MySQL、Redis、RabbitMQ 已就绪** 的前提下，启动 7 个 Spring Boot 应用（网关 + 6 个业务服务）。可用 IDE 多实例运行，或参考 [deploy/README.md](deploy/README.md) 中的 `mvn -pl <module> spring-boot:run` 命令；也可使用 `deploy/scripts/start-backend.sh` 一键拉起。

启动后注册中心应能看到各 `*-service`；对外统一入口：**`http://localhost:8080`**。

### 3. 启动前端

```bash
# 买家端
cd frontend/buyer-web && npm install && npm run dev

# 平台管理端
cd frontend/admin-web && npm install && npm run dev

# 商家端
cd frontend/merchant-web && npm install && npm run dev
```

小程序：使用微信开发者工具打开 `frontend/miniapp`，将请求基址指向网关（见 `utils/request.js`）。

更细的部署说明见 [deploy/README.md](deploy/README.md)。

---

## 默认账号

首次启动 **identity-service** 时会写入以下账号（密码均为 **`123456`**）：

| 用户名 | 角色 | 适用端 |
|--------|------|--------|
| **admin** | 平台管理员 | admin-web |
| **buyer1** | 买家 | buyer-web / miniapp |
| **merchant1** | 商家 | merchant-web（绑定种子店铺「荣耀官方旗舰店」） |

---

## 核心业务流

### 买家

浏览首页（轮播 / 导航 / 热搜）→ 分类或店铺筛选商品 → 详情 / 评价 / 收藏 → 加购 → 选择地址与优惠券 → 下单 → **Mock 支付**（扣库存、赠送积分）→ 查看物流 → 确认收货 → 售后（支持全额/部分退款申请）。

### 商家

登录商家端 → 查看本店信息 → 发布商品（SKU）→ 维护店铺热搜词；（订单发货目前在平台 **admin-web** 订单管理中操作，课设级简化。）

### 平台

管理品牌 / 店铺审核 / 平台热搜与规格属性 → 商品与库存 → 订单发货 → 用户管理 → 优惠券与秒杀 → 售后审核与退款标记。

---

## 功能清单（摘要）

- **用户**：注册登录、资料、改密、收货地址、商品收藏、**积分余额与流水**（支付按实付金额赠送）
- **商品**：三级分类树、品牌/店铺、多维列表筛选与排序、轮播、评价
- **交易**：购物车、优惠券抵扣、订单状态（含已支付取消 → **退款中**）、状态流水
- **营销**：优惠券 CRUD、秒杀活动
- **售后**：申请、审核、退款金额与类型（FULL / PARTIAL）
- **权限**：JWT + `@RequireRole`（ADMIN / MERCHANT / BUYER），网关对 `/admin/` 路径校验管理员

完整需求对照见 [docs/SRS_COVERAGE.md](docs/SRS_COVERAGE.md)；接口列表见 [docs/API.md](docs/API.md)；工程化能力见 [docs/ENGINEERING.md](docs/ENGINEERING.md)。

---

## 项目结构

```text
HonorCloudMall/
├── backend/                 # Maven 多模块微服务
│   ├── gateway/
│   ├── identity-service/
│   ├── product-service/
│   ├── inventory-service/
│   ├── trade-service/
│   ├── promotion-service/
│   ├── aftersale-service/
│   └── common/              # core / web / security / redis / mq
├── frontend/
│   ├── buyer-web/
│   ├── admin-web/
│   ├── merchant-web/
│   └── miniapp/
├── deploy/                  # docker-compose、MySQL 脚本、启停脚本
└── docs/                    # API、SRS 对照、需求/设计 PDF
```

---

## 技术栈

| 层次 | 技术 |
|------|------|
| 后端 | Java 17、Spring Boot 3.2、Spring Cloud 2023、Spring Cloud Alibaba（Nacos）、MyBatis-Plus、OpenFeign |
| 安全 | JWT（common-security） |
| 数据 | MySQL（多库）、Redis、RabbitMQ |
| 前端 | Vue 3、Vue Router、Element Plus、Vite |
| 部署 | Docker Compose、后端多阶段 [backend/Dockerfile](backend/Dockerfile) |

---

## 课设级说明（未实现或简化）

| 项 | 说明 |
|----|------|
| 分布式事务 | 未接入 Seata，跨服务以本地事务 + Feign 为主 |
| 搜索 | Elasticsearch 未接入，商品搜索为 MySQL 模糊查询 |
| 支付 | 无真实微信/支付宝，支付接口为 Mock |
| 短信 / 物流 | 物流单号字段 + 管理端录入，无第三方对接 |
| RBAC | 平台角色/菜单表已预留，完整菜单权限 UI 为简化版 |

---

## 常见问题

**Q：前端请求 401？**  
先登录对应端并确认 `localStorage` 中有 token（买家 `token`，管理端 `admin_token`，商家 `merchant_token`），且网关与 identity 服务已启动。

**Q：服务启动报连不上 Nacos / MySQL？**  
先确认 `deploy` 下基础设施已健康，各服务 `application.yml` 中 Nacos 地址为 `127.0.0.1:8848`。

**Q：merchant1 提示未绑定店铺？**  
需使用全新数据库或确保 `product-service` 种子数据已写入店铺且 `owner_user_id` 与商家用户 ID 一致（默认商家为第 3 个种子用户）。

---

## 文档索引

- [deploy/README.md](deploy/README.md) — 部署与启动命令
- [docs/API.md](docs/API.md) — HTTP 接口摘要
- [docs/SRS_COVERAGE.md](docs/SRS_COVERAGE.md) — 与需求说明书功能对照
- `docs/网上商城系统/*.pdf` — 软件需求规格说明书、概要设计说明书

---

## 许可与课程

本项目为课程微服务商城实践代码，仅供学习与交流使用。
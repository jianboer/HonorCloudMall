# HonorCloudMall 部署说明

本文档描述本地开发环境从零启动的顺序。项目总览与功能说明见仓库根目录 [README.md](../README.md)。

---

## 0. 前置条件

- Docker、Docker Compose 可用
- JDK **17**、Maven **3.9+**
- Node.js **18+**（前端）
- 本机 **8080–8087**、**5173–5175**、**8848**（Nacos）等端口未被占用

---

## 1. 启动基础设施

在 `deploy` 目录下执行：

```bash
chmod +x scripts/start-infra.sh scripts/start-backend.sh
./scripts/start-infra.sh
```

将拉起：

| 组件 | 说明 |
|------|------|
| MySQL | 多库初始化脚本 [mysql/init.sql](mysql/init.sql) |
| Redis | 缓存 |
| RabbitMQ | 订单等消息 |
| Nacos | 服务注册与发现（默认 `127.0.0.1:8848`） |

**已有旧库时**：按版本顺序执行增量脚本（仅需执行你当前库尚未包含的版本）：

`migrate-v0.3.sql` → … → [migrate-v1.0.sql](mysql/migrate-v1.0.sql) → [migrate-v1.1.sql](mysql/migrate-v1.1.sql) → [migrate-v1.2.sql](mysql/migrate-v1.2.sql)（专题/首页位）→ [migrate-v1.3.sql](mysql/migrate-v1.3.sql)（`honor_search`）。

全新环境只需 `init.sql`，已合并至 v0.8 结构。

---

## 2. 编译并启动后端

```bash
cd ../backend
mvn -DskipTests package
```

确认 Nacos 中基础设施与配置正常后，启动 **8** 个应用（**先业务服务亦可，但网关需最后或同时对外**）：

```bash
mvn -pl identity-service spring-boot:run
mvn -pl product-service spring-boot:run
mvn -pl inventory-service spring-boot:run
mvn -pl promotion-service spring-boot:run
mvn -pl trade-service spring-boot:run
mvn -pl aftersale-service spring-boot:run
mvn -pl search-service spring-boot:run
mvn -pl gateway spring-boot:run
```

也可用 IDE 分别运行各模块的 `*Application` 主类。

**一键启动**（多进程后台）：

```bash
cd ../deploy
./scripts/start-backend.sh
```

| 服务 | 端口 |
|------|------|
| gateway | 8080 |
| identity-service | 8081 |
| product-service | 8082 |
| inventory-service | 8083 |
| trade-service | 8084 |
| promotion-service | 8085 |
| aftersale-service | 8086 |
| search-service | 8087 |

**对外 API 基址**（前端代理目标）：`http://localhost:8080`

健康检查：浏览器或 `curl` 访问 `http://localhost:8080/api/products?page=1&size=1`（应返回商品分页 JSON）。

---

## 3. 启动前端

可选脚本（三个 dev 服务并行，需本机已 `npm install` 过各目录）：

```bash
chmod +x scripts/start-frontends.sh
./scripts/start-frontends.sh
```

## 3.1 单独启动

各前端开发服务器会将 `/api` 代理到网关 `8080`。

```bash
# 买家端
cd ../frontend/buyer-web && npm install && npm run dev
# http://localhost:5173

# 平台管理端
cd ../frontend/admin-web && npm install && npm run dev
# http://localhost:5174

# 商家端
cd ../frontend/merchant-web && npm install && npm run dev
# http://localhost:5175
```

| 端 | localStorage Token 键 | 登录接口 |
|----|-------------------------|----------|
| buyer-web | `token` | `POST /api/auth/login` |
| admin-web | `admin_token` | 同上，需 **ADMIN** 角色 |
| merchant-web | `merchant_token` | 同上，需 **MERCHANT**（或 ADMIN） |

**微信小程序**：用微信开发者工具打开 `../frontend/miniapp`，按 `utils/request.js` 将基址指向网关。

---

## 4. 默认账号

`identity-service` **首次启动**会写入种子用户（密码均为 `123456`）：

| 用户名 | 密码 | 角色 | 使用端 |
|--------|------|------|--------|
| admin | 123456 | ADMIN | admin-web |
| buyer1 | 123456 | BUYER | buyer-web / miniapp |
| merchant1 | 123456 | MERCHANT | merchant-web |

`product-service` 种子数据会为 **merchant1**（对应用户 ID 一般为 **3**）绑定店铺「荣耀官方旗舰店」。若商家端提示「尚未绑定店铺」，请使用全新数据库或确认已执行最新 `init.sql` / `migrate-v0.3.sql` 且 product、identity 服务均已成功启动过一次。

---

## 5. 推荐联调顺序

1. 基础设施就绪 → 启动全部后端 → 用 **buyer1** 登录买家端浏览商品  
2. **admin** 登录管理端：库存、发货、售后审核  
3. **merchant1** 登录商家端：查看店铺、发布商品、热搜词  
4. 买家下单 → Mock 支付 → 管理端发货 → 买家确认收货 / 售后  

---

## 6. 常见问题

| 现象 | 处理 |
|------|------|
| 服务注册失败 | 检查 Nacos、MySQL 容器是否运行；`application.yml` 中 `server-addr: 127.0.0.1:8848` |
| 前端 401 | 对应端先登录；确认 gateway、identity-service 已启动 |
| 跨域 | 经网关与 Vite 代理访问，勿绕过网关直连接口服务端口 |
| Maven 模块找不到 | 在 `backend` 目录执行，父 POM 为 `backend/pom.xml` |

---

## 7. 统一门户（单端口）

```bash
cd deploy
docker compose -f docker-compose.yml -f docker-compose.portal.yml up -d --build portal
```

| 端 | 地址 |
|----|------|
| 买家 | http://localhost:8088/ |
| 管理 | http://localhost:8088/admin/ |
| 商家 | http://localhost:8088/merchant/ |

---

## 8. Docker 静态前端（分端口）

网关在本机 `8080` 已启动时，可构建三端静态站点（容器内 Nginx 反代 `/api` → 宿主机网关）：

```bash
cd deploy
docker compose -f docker-compose.yml -f docker-compose.web.yml up -d --build buyer-web admin-web merchant-web
```

| 服务 | 地址 |
|------|------|
| 买家端 | http://localhost:5173 |
| 管理端 | http://localhost:5174 |
| 商家端 | http://localhost:5175 |

---

## 9. 相关文档

- [docs/API.md](../docs/API.md) — 接口摘要  
- [docs/SRS_COVERAGE.md](../docs/SRS_COVERAGE.md) — 需求说明书对照  
- [backend/Dockerfile](../backend/Dockerfile) — 后端镜像多阶段构建（可选）
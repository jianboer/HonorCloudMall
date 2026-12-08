# HonorCloudMall

拔尖 · 微服务 · 商城 · v4.1

HonorCloudMall 是一套可运行的微服务电商参考实现，覆盖买家端 Web、管理端 Web、微信小程序，以及完整的后端服务与 Docker 基础设施。

## 架构

- **gateway**（8080）：Spring Cloud Gateway + JWT 鉴权
- **identity-service**（8081）：注册登录、用户资料
- **product-service**（8082）：类目、商品、SKU
- **inventory-service**（8083）：库存查询与扣减
- **trade-service**（8084）：购物车、下单、支付（Mock）
- **promotion-service**（8085）：优惠券
- **aftersale-service**（8086）：售后申请

中间件：MySQL、Redis、RabbitMQ、Nacos（见 `deploy/docker-compose.yml`）。

## 快速开始

1. 启动基础设施：`deploy/scripts/start-infra.sh`
2. 编译后端：`cd backend && mvn -DskipTests package`
3. 启动 7 个 Spring Boot 应用（网关 + 6 个业务服务）
4. 前端：
   - `frontend/buyer-web` → `npm i && npm run dev`
   - `frontend/admin-web` → `npm i && npm run dev`
   - `frontend/miniapp` → 微信开发者工具导入

详细说明见 [deploy/README.md](deploy/README.md)。

## 默认账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | 123456 | 管理员 |
| buyer1 | 123456 | 买家 |

## 主流程

浏览商品 → 加购 →（可选优惠券）→ 创建订单 → 支付扣库存 → 售后申请

## 技术栈

Java 17 · Spring Boot 3.2 · Spring Cloud 2023 · Spring Cloud Alibaba · MyBatis-Plus · Vue 3 · Element Plus · 微信小程序
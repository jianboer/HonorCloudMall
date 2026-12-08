# HonorCloudMall 部署说明

## 1. 启动基础设施

```bash
chmod +x scripts/start-infra.sh
./scripts/start-infra.sh
```

包含：MySQL、Redis、RabbitMQ、Nacos。

## 2. 编译并启动后端

需要 JDK 17 + Maven 3.9+。

```bash
cd ../backend
mvn -DskipTests package
# 分别启动（推荐 IDE 或多个终端）
mvn -pl gateway spring-boot:run
mvn -pl identity-service spring-boot:run
mvn -pl product-service spring-boot:run
mvn -pl inventory-service spring-boot:run
mvn -pl promotion-service spring-boot:run
mvn -pl trade-service spring-boot:run
mvn -pl aftersale-service spring-boot:run
```

或使用 `scripts/start-backend.sh`（会并行拉起全部服务）。

## 3. 前端

```bash
cd ../frontend/buyer-web && npm install && npm run dev   # :5173
cd ../frontend/admin-web && npm install && npm run dev   # :5174
```

小程序：用微信开发者工具打开 `frontend/miniapp`。

## 4. 默认账号

| 用户 | 密码 | 角色 |
|------|------|------|
| admin | 123456 | ADMIN |
| buyer1 | 123456 | BUYER |

网关地址：`http://localhost:8080`
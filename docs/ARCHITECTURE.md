# 架构对照：macrozheng/mall ↔ HonorCloudMall

参考仓库：[macrozheng/mall](https://github.com/macrozheng/mall)（本目录 `mall-master` 为单体多模块版；[mall-swarm](https://github.com/macrozheng/mall-swarm) 为 Spring Cloud 版）。HonorCloudMall 在 **微服务 + 分库** 前提下对齐其 **模块职责边界**，而不是复制单体打包方式。

## 模块映射

| macrozheng/mall | HonorCloudMall | 说明 |
|-----------------|----------------|------|
| **mall-common** | `backend/common/common-core` | 统一响应、错误码、工具常量 |
| **mall-security** | `common-security` + 网关 `JwtAuthGlobalFilter` | JWT；各服务 `common-web` 的 `@RequireRole` |
| **mall-portal** | 买家 API 聚合 | 业务能力分散在 identity/product/trade/…；网关 **`/api/portal/**`** 重写为 `/api/**`（BFF 门面） |
| **mall-admin** | 管理端 API | `*/admin/**`、`/api/products/admin/**`、商家 `merchant/**`；前端 admin-web / merchant-web |
| **mall-search** | **`search-service` (:8087)** | 独立搜索服务 + `honor_search` 库；当前 MySQL 索引，接口对齐 ES 版 `importAll` / `search` |
| **mall-mbg** | 手写 MyBatis-Plus 实体 | 课设规模未引入代码生成器 |
| （无） | **inventory / aftersale / gateway** | 云原生拆分：库存、售后、网关限流与审计 |

## 运行拓扑

```text
                    ┌─────────────────────────────────────┐
                    │           gateway :8080              │
                    │  JWT · 限流 · /api/portal 门面       │
                    └───────────┬─────────────────────────┘
                                │
     ┌──────────────┬───────────┼───────────┬──────────────┐
     ▼              ▼           ▼           ▼              ▼
 identity      product      trade      promotion     search
  :8081         :8082        :8084       :8085        :8087
     │              │           │           │              │
     │         inventory    aftersale       │         honor_search
     │           :8083       :8086          │              │
     └──────────────┴───────────┴───────────┴──────────────┘
                           MySQL 多库 + Redis + RabbitMQ
```

## API 风格

| 场景 | mall | 我们 |
|------|------|------|
| 买家直连（兼容旧前端） | `mall-portal` 根路径 | `/api/products`、`/api/trade`… |
| 买家 portal 门面 | 独立应用上下文 | **`/api/portal/products`** → 同 `/api/products` |
| 商品搜索 | `mall-search` `/esProduct/search` | **`/api/search/products`**（`sort` 0–4 与 mall 一致） |
| 重建索引 | `POST …/importAll` | **`POST /api/search/admin/import-all`**（ADMIN） |

## 演进

- 将 `search-service` 的 `search_products` 存储换为 **Elasticsearch**，Feign 导入逻辑可保持不变。
- 需要更强「portal 单应用」时，可再抽 **portal-service** BFF，由网关只暴露 `/api/portal/**`。
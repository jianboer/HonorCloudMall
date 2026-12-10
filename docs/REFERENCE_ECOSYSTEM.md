# 参考开源电商生态与 HonorCloudMall 映射

本仓库旁目录解压自社区常见电商参考实现（**仅作架构与功能对标，不直接合并其源码**）：

| 参考项目 | 形态 | 可借鉴点 | HonorCloudMall 落地 |
|---------|------|---------|---------------------|
| **macrozheng/mall**（`mall-master`） | 单体 + 前台门户 | 首页内容、优选专区、限时购、品牌/专题、退货原因 | v2.0：优选专区、限时购、平台退货地址；已有专题/品牌/满减/优惠券 |
| **macrozheng/mall-swarm** | Gateway + auth + portal + search + ES | 网关鉴权白名单、门户聚合、搜索索引 | 已有 gateway JWT 白名单、search-service 全量导入、商品变更同步 |
| **mall4cloud** | 多微服务 + Seata + RocketMQ + ES | 拆单、分布式事务、消息驱动库存 | 已有 RabbitMQ 扣库存；**未**引入 Seata/RocketMQ（课程复杂度权衡） |
| **yudao-cloud**（部分解压） | 模块化中台 | 会员、营销、支付、工作流 | 已有 identity RBAC、营销（秒杀/拼团/券）、创新模块；未整包移植 yudao 模块 |
| **chatwoot-develop** | 独立客服 Rails | 多渠道收件箱 | 自研 **订单咨询**（aftersale + trade 快照），见 [CHATWOOT_INTEGRATION.md](CHATWOOT_INTEGRATION.md) |

## v2.0 新增（对标 mall）

- **product-service**：`GET /api/home/preference-areas`，管理端 CRUD `/admin`
- **promotion-service**：`GET /api/promotions/flash/ongoing`，`POST /api/promotions/flash/admin/save`
- **trade-service**：`GET /api/trade/settings/return-address`，`POST /api/trade/settings/admin/return-address`
- 库表：`migrate-v2.0.sql`（或全新 `init.sql`）

## 建议后续（未实现）

- mall4cloud 级 **分布式事务**（Seata）与 **独立支付/结算** 服务
- mall-search 同款 **Elasticsearch** 集群（当前为 search-service 内置索引）
- ~~营销限时购下单~~（v2.1：`claim` + `POST /trade/orders/flash` 核销）
- ~~自动确认收货~~（`order_auto_confirm_days` + `OrderMaintenanceJob`）
- yudao **工作流** 审批（售后/调价）
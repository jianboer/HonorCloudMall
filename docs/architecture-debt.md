# 架构债务（已知、暂缓重构）

以下问题已核实存在，但涉及大范围拆分/接口契约变更，本轮以文档登记，后续迭代处理。

## 5. TradeOrderServiceImpl 上帝类

`backend/trade-service/.../TradeOrderServiceImpl.java` 单类承载购物车、多种下单、支付、取消、物流、统计、售后、Outbox、重复单检测、规格换货等，依赖注入过多，违反单一职责。

**后续建议**：按领域拆为 `CartService` / `OrderCreateService` / `PaymentService` / `FulfillmentService` / `AftersaleBridgeService` 等，保留门面或应用服务编排。

## 7. Controller 直接返回数据库实体

如 `TradeController` 返回 `ApiResponse<Order>`、`ApiResponse<List<CartItem>>`，实体字段直接透出前端，存在敏感字段泄漏与表结构耦合风险。

**后续建议**：统一 VO/DTO 出站模型，实体仅留在 Service/Mapper 层。

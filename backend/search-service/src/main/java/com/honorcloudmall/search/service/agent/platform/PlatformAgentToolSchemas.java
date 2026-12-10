package com.honorcloudmall.search.service.agent.platform;

import com.honorcloudmall.search.service.agent.AgentToolSchemas;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class PlatformAgentToolSchemas extends AgentToolSchemas {
  @Override
  public List<Map<String, Object>> openAiTools() {
    List<Map<String, Object>> tools = new ArrayList<>();
    tools.add(fn("platform_trade_stats", "全站交易统计", Map.of()));
    tools.add(fn("platform_robustness_stats", "补偿/死信统计", Map.of()));
    tools.add(fn("platform_list_orders", "全站订单分页", Map.of(
        "status", prop("string", "订单状态"),
        "page", prop("integer", "页码"))));
    tools.add(fn("platform_ship_order", "平台发货", Map.of(
        "orderId", req("integer", "订单ID"),
        "shippingCompany", req("string", "物流公司"),
        "trackingNo", req("string", "运单号"))));
    tools.add(fn("platform_pending_products", "待审商品", Map.of(
        "page", prop("integer", "页码"))));
    tools.add(fn("platform_audit_product", "审核商品", Map.of(
        "productId", req("integer", "商品ID"),
        "pass", req("boolean", "true通过 false驳回"))));
    tools.add(fn("platform_list_shops", "全部店铺", Map.of()));
    tools.add(fn("platform_audit_shop", "店铺状态", Map.of(
        "shopId", req("integer", "店铺ID"),
        "status", req("integer", "1营业 0休息"))));
    tools.add(fn("platform_list_aftersales", "售后单列表", Map.of(
        "status", prop("string", "状态"),
        "page", prop("integer", "页码"))));
    tools.add(fn("platform_approve_aftersale", "审批售后", Map.of(
        "id", req("integer", "售后单ID"),
        "pass", req("boolean", "是否同意"))));
    tools.add(fn("platform_refund_aftersale", "退款", Map.of(
        "id", req("integer", "售后单ID"),
        "amount", prop("number", "退款金额可空"))));
    tools.add(fn("platform_rebuild_search_index", "全量重建搜索索引", Map.of()));
    return tools;
  }
}
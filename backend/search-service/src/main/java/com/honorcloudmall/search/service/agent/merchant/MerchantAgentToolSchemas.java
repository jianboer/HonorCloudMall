package com.honorcloudmall.search.service.agent.merchant;

import com.honorcloudmall.search.service.agent.AgentToolSchemas;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class MerchantAgentToolSchemas extends AgentToolSchemas {
  @Override
  public List<Map<String, Object>> openAiTools() {
    List<Map<String, Object>> tools = new ArrayList<>();
    tools.add(fn("list_my_shops", "列出账号下所有店铺", Map.of()));
    tools.add(fn("get_shop_dashboard", "店铺经营统计（订单、待发货、成交额）", Map.of(
        "shopId", prop("integer", "店铺ID，可省略用当前上下文"))));
    tools.add(fn("list_shop_orders", "分页查本店订单", Map.of(
        "shopId", prop("integer", "店铺ID"),
        "status", prop("string", "PAID/SHIPPED 等"),
        "page", prop("integer", "页码"))));
    tools.add(fn("get_order_fulfillments", "订单履约分包状态", Map.of(
        "shopId", prop("integer", "店铺ID"),
        "orderId", req("integer", "订单ID"))));
    tools.add(fn("ship_shop_order", "对本店履约单发货", Map.of(
        "shopId", prop("integer", "店铺ID"),
        "orderId", req("integer", "订单ID"),
        "shippingCompany", req("string", "物流公司"),
        "trackingNo", req("string", "运单号"))));
    tools.add(fn("list_shop_products", "本店商品分页", Map.of(
        "shopId", prop("integer", "店铺ID"),
        "page", prop("integer", "页码"))));
    tools.add(fn("list_shop_low_stock", "低库存 SKU", Map.of(
        "shopId", prop("integer", "店铺ID"),
        "threshold", prop("integer", "阈值默认10"))));
    tools.add(fn("list_shop_reviews", "买家评价列表", Map.of(
        "shopId", prop("integer", "店铺ID"))));
    tools.add(fn("reply_shop_review", "回复评价", Map.of(
        "shopId", prop("integer", "店铺ID"),
        "reviewId", req("integer", "评价ID"),
        "reply", req("string", "回复内容"))));
    tools.add(fn("list_shop_banners", "店铺 Banner", Map.of(
        "shopId", prop("integer", "店铺ID"))));
    return tools;
  }
}
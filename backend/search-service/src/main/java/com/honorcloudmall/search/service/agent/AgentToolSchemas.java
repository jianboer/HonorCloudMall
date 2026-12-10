package com.honorcloudmall.search.service.agent;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class AgentToolSchemas {
  public List<Map<String, Object>> openAiTools() {
    return List.of(
        fn("search_products", "搜索在售商品", Map.of(
            "keyword", prop("string", "关键词"),
            "maxPrice", prop("number", "最高价"),
            "minPrice", prop("number", "最低价"),
            "sort", prop("integer", "0相关1新品2销量3价升4价降"),
            "limit", prop("integer", "条数最多10"))),
        fn("get_product_detail", "查看商品详情与 SKU 列表（下单需要 skuId）", Map.of(
            "productId", req("integer", "商品ID"))),
        fn("list_addresses", "列出用户收货地址", Map.of()),
        fn("list_cart", "查看购物车", Map.of()),
        fn("add_to_cart", "加入购物车", Map.of(
            "skuId", req("integer", "SKU ID"),
            "quantity", prop("integer", "数量默认1"))),
        fn("preview_cart_order", "购物车运费与应付试算", Map.of(
            "addressId", prop("integer", "地址ID，可省略用默认"))),
        fn("create_order_from_cart", "从购物车创建订单（未支付）", Map.of(
            "addressId", prop("integer", "地址ID"),
            "remark", prop("string", "备注"))),
        fn("buy_now", "立即购买指定 SKU", Map.of(
            "skuId", req("integer", "SKU ID"),
            "quantity", prop("integer", "数量"),
            "addressId", prop("integer", "地址ID"),
            "remark", prop("string", "备注"))),
        fn("list_orders", "我的订单列表", Map.of(
            "status", prop("string", "CREATED/PAID/SHIPPED/COMPLETED 等"),
            "page", prop("integer", "页码"))),
        fn("pay_order", "模拟支付订单", Map.of(
            "orderId", req("integer", "订单ID"))));
  }

  public List<Map<String, Object>> toolCatalog() {
    return openAiTools().stream()
        .map(t -> Map.<String, Object>of(
            "name", ((Map<?, ?>) t.get("function")).get("name"),
            "description", ((Map<?, ?>) t.get("function")).get("description")))
        .toList();
  }

  private static Map<String, Object> fn(String name, String description, Map<String, Object> properties) {
    List<String> required = properties.entrySet().stream()
        .filter(e -> e.getValue() instanceof Map<?, ?> m && Boolean.TRUE.equals(m.get("x-required")))
        .map(Map.Entry::getKey)
        .toList();
    Map<String, Object> props = new java.util.LinkedHashMap<>();
    for (var e : properties.entrySet()) {
      Object v = e.getValue();
      if (v instanceof Map<?, ?> m) {
        Map<String, Object> copy = new java.util.LinkedHashMap<>();
        m.forEach((k, val) -> {
          if (!"x-required".equals(k)) {
            copy.put(String.valueOf(k), val);
          }
        });
        props.put(e.getKey(), copy);
      }
    }
    Map<String, Object> parameters = new java.util.LinkedHashMap<>();
    parameters.put("type", "object");
    parameters.put("properties", props);
    if (!required.isEmpty()) {
      parameters.put("required", required);
    }
    Map<String, Object> function = Map.of(
        "name", name,
        "description", description,
        "parameters", parameters);
    return Map.of("type", "function", "function", function);
  }

  private static Map<String, Object> prop(String type, String description) {
    return Map.of("type", type, "description", description);
  }

  private static Map<String, Object> req(String type, String description) {
    return Map.of("type", type, "description", description, "x-required", true);
  }
}
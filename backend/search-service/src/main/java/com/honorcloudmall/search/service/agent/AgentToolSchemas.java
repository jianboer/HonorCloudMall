package com.honorcloudmall.search.service.agent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** 买家导购工具 schema；标为 Primary，避免与商家/平台子类注入冲突。 */
@Component
@Primary
public class AgentToolSchemas {
  public List<Map<String, Object>> openAiTools() {
    List<Map<String, Object>> tools = new ArrayList<>();
    tools.add(fn("search_products", "搜索在售商品，返回 productId 与最低价", Map.of(
        "keyword", prop("string", "关键词，可空"),
        "maxPrice", prop("number", "最高价"),
        "minPrice", prop("number", "最低价"),
        "sort", prop("integer", "0相关 1新品 2销量 3价升 4价降"),
        "limit", prop("integer", "条数最多10"))));
    tools.add(fn("recommend_by_profile", "按用户画像与关联标签推荐商品（猜你喜欢/配套场景）", Map.of(
        "limit", prop("integer", "条数最多12，默认8"))));
    tools.add(fn("get_product_detail", "查看商品详情及全部 SKU（下单必须用返回的 skuId）", Map.of(
        "productId", req("integer", "商品ID"))));
    tools.add(fn("get_sku_info", "按 skuId 查询 SKU 价格与所属商品", Map.of(
        "skuId", req("integer", "SKU ID"))));
    tools.add(fn("list_scene_bundles", "列出场景购套装及包含的 skuId", Map.of()));
    tools.add(fn("list_flash_deals", "当前限时购活动列表（含 flashItemId、skuId）", Map.of()));
    tools.add(fn("list_seckill_deals", "当前秒杀活动列表（含 activityId、skuId）", Map.of()));
    tools.add(fn("list_store_coupons", "商城可领取的优惠券", Map.of()));
    tools.add(fn("list_my_coupons", "当前用户已领取的优惠券", Map.of()));
    tools.add(fn("claim_coupon", "领取优惠券到账户", Map.of(
        "code", req("string", "优惠券 code"))));
    tools.add(fn("claim_flash_slot", "领取限时购抢购资格（下单前调用）", Map.of(
        "flashItemId", req("integer", "限时购 itemId"))));
    tools.add(fn("claim_seckill_slot", "领取秒杀资格（下单前调用）", Map.of(
        "seckillActivityId", req("integer", "秒杀活动 id"))));
    tools.add(fn("list_addresses", "列出用户收货地址", Map.of()));
    tools.add(fn("list_cart", "查看购物车明细", Map.of()));
    tools.add(fn("get_cart_count", "购物车 SKU 种类数", Map.of()));
    tools.add(fn("add_to_cart", "加入购物车", Map.of(
        "skuId", req("integer", "SKU ID"),
        "quantity", prop("integer", "数量默认1"))));
    tools.add(fn("update_cart_item", "修改购物车中 SKU 数量", Map.of(
        "skuId", req("integer", "SKU ID"),
        "quantity", req("integer", "新数量，0 表示删除"))));
    tools.add(fn("remove_from_cart", "从购物车移除 SKU", Map.of(
        "skuId", req("integer", "SKU ID"))));
    tools.add(fn("preview_cart_order", "购物车订单试算运费与应付", Map.of(
        "addressId", prop("integer", "地址ID，可省略"))));
    tools.add(fn("create_order_from_cart", "从购物车创建待支付订单", Map.of(
        "addressId", prop("integer", "地址ID"),
        "remark", prop("string", "备注"))));
    tools.add(fn("buy_now", "立即购买指定 SKU", Map.of(
        "skuId", req("integer", "SKU ID"),
        "quantity", prop("integer", "数量"),
        "addressId", prop("integer", "地址ID"),
        "remark", prop("string", "备注"))));
    tools.add(fn("create_flash_order", "限时购下单（须先 claim_flash_slot）", Map.of(
        "flashItemId", req("integer", "flashItemId"),
        "addressId", prop("integer", "地址ID"),
        "remark", prop("string", "备注"))));
    tools.add(fn("create_seckill_order", "秒杀下单（须先 claim_seckill_slot）", Map.of(
        "seckillActivityId", req("integer", "秒杀活动 id"),
        "addressId", prop("integer", "地址ID"),
        "remark", prop("string", "备注"))));
    tools.add(fn("list_orders", "我的订单分页", Map.of(
        "status", prop("string", "CREATED/PAID/SHIPPED/COMPLETED 等"),
        "keyword", prop("string", "订单号关键字"),
        "page", prop("integer", "页码"))));
    tools.add(fn("get_order_detail", "订单详情含商品行", Map.of(
        "orderId", req("integer", "订单ID"))));
    tools.add(fn("track_order_logistics", "查询订单物流轨迹", Map.of(
        "orderId", req("integer", "订单ID"))));
    tools.add(fn("cancel_order", "取消订单", Map.of(
        "orderId", req("integer", "订单ID"))));
    tools.add(fn("confirm_order_receipt", "确认收货", Map.of(
        "orderId", req("integer", "订单ID"))));
    tools.add(fn("pay_order", "模拟支付订单", Map.of(
        "orderId", req("integer", "订单ID"))));
    return tools;
  }

  public List<Map<String, Object>> openAiTools(Set<String> allowedNames) {
    if (allowedNames == null || allowedNames.isEmpty()) {
      return List.of();
    }
    return openAiTools().stream()
        .filter(t -> {
          String name = String.valueOf(((Map<?, ?>) t.get("function")).get("name"));
          return allowedNames.contains(name);
        })
        .collect(Collectors.toList());
  }

  public List<Map<String, Object>> toolCatalog() {
    return openAiTools().stream()
        .map(t -> Map.<String, Object>of(
            "name", ((Map<?, ?>) t.get("function")).get("name"),
            "description", ((Map<?, ?>) t.get("function")).get("description")))
        .toList();
  }

  protected static Map<String, Object> fn(String name, String description, Map<String, Object> properties) {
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

  protected static Map<String, Object> prop(String type, String description) {
    return Map.of("type", type, "description", description);
  }

  protected static Map<String, Object> req(String type, String description) {
    return Map.of("type", type, "description", description, "x-required", true);
  }
}
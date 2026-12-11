package com.honorcloudmall.search.service.agent;

import java.util.List;
import java.util.Optional;

public final class AgentToolCatalog {
  public record ToolDef(
      String name,
      String label,
      String category,
      String description,
      boolean defaultEnabled) {}

  private static final List<ToolDef> ALL = List.of(
      new ToolDef("search_products", "搜索商品", "浏览", "按关键词/价格搜索在售商品", true),
      new ToolDef("recommend_by_profile", "画像关联推荐", "浏览", "根据浏览/购买兴趣与关联标签推荐（含本类与配套）", true),
      new ToolDef("get_product_detail", "商品与 SKU 详情", "浏览", "查看商品下全部规格与 skuId", true),
      new ToolDef("get_sku_info", "SKU 信息", "浏览", "按 skuId 查价格、所属商品", true),
      new ToolDef("list_scene_bundles", "场景套装", "浏览", "智慧服务场景购套装与包含 SKU", true),
      new ToolDef("list_flash_deals", "限时购活动", "营销", "当前进行中的限时购条目", true),
      new ToolDef("list_seckill_deals", "秒杀活动", "营销", "当前进行中的秒杀活动", true),
      new ToolDef("list_store_coupons", "可领优惠券", "营销", "商城当前可领取的优惠券", true),
      new ToolDef("list_my_coupons", "我的优惠券", "营销", "已领取未使用的优惠券", true),
      new ToolDef("claim_coupon", "领取优惠券", "营销", "按优惠码领取到账户", true),
      new ToolDef("claim_flash_slot", "抢购限时购资格", "营销", "限时购下单前须领取资格", true),
      new ToolDef("claim_seckill_slot", "抢购秒杀资格", "营销", "秒杀下单前须领取资格", true),
      new ToolDef("list_addresses", "查看收货地址", "账户", "列出地址供下单选用", true),
      new ToolDef("list_cart", "查看购物车", "购物车", "查看当前购物车明细", true),
      new ToolDef("get_cart_count", "购物车件数", "购物车", "购物车 SKU 种类数量", true),
      new ToolDef("add_to_cart", "加入购物车", "购物车", "将 SKU 加入购物车", true),
      new ToolDef("update_cart_item", "修改购物车数量", "购物车", "调整某 SKU 购买数量", true),
      new ToolDef("remove_from_cart", "移出购物车", "购物车", "删除购物车中的 SKU", true),
      new ToolDef("preview_cart_order", "订单试算", "下单", "估算运费与应付金额", true),
      // 课程演示默认开启下单/支付；生产可在权限设置中关闭
      new ToolDef("create_order_from_cart", "购物车下单", "下单", "从购物车创建待支付订单", true),
      new ToolDef("buy_now", "立即购买", "下单", "跳过购物车直接下单", true),
      new ToolDef("create_flash_order", "限时购下单", "下单", "凭 flashItemId 创建订单", false),
      new ToolDef("create_seckill_order", "秒杀下单", "下单", "凭 seckillActivityId 创建订单", false),
      new ToolDef("list_orders", "我的订单", "订单", "按状态/关键词查订单", true),
      new ToolDef("get_order_detail", "订单详情", "订单", "查看订单明细行", true),
      new ToolDef("track_order_logistics", "物流轨迹", "订单", "已发货订单的物流信息", true),
      new ToolDef("cancel_order", "取消订单", "订单", "取消待支付等可取消订单", false),
      new ToolDef("confirm_order_receipt", "确认收货", "订单", "将订单标记为已收货", false),
      new ToolDef("pay_order", "模拟支付", "支付", "对订单执行 MOCK 支付", true));

  private AgentToolCatalog() {}

  public static List<ToolDef> all() {
    return ALL;
  }

  public static Optional<ToolDef> find(String name) {
    return ALL.stream().filter(t -> t.name().equals(name)).findFirst();
  }

  public static boolean isKnown(String name) {
    return find(name).isPresent();
  }
}
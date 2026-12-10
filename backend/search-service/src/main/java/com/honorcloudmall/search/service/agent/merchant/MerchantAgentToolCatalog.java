package com.honorcloudmall.search.service.agent.merchant;

import java.util.List;
import java.util.Optional;

public final class MerchantAgentToolCatalog {
  public record ToolDef(String name, String label, String category, String description, boolean defaultEnabled) {}

  private static final List<ToolDef> ALL = List.of(
      new ToolDef("list_my_shops", "我的店铺", "店铺", "列出当前账号拥有的店铺", true),
      new ToolDef("get_shop_dashboard", "店铺概览", "店铺", "订单与成交统计数据", true),
      new ToolDef("list_shop_orders", "店铺订单", "订单", "按状态分页查本店相关订单", true),
      new ToolDef("get_order_fulfillments", "履约分单", "订单", "查看订单下各店铺履约状态", true),
      new ToolDef("ship_shop_order", "订单发货", "订单", "填写物流公司与单号发货", false),
      new ToolDef("list_shop_products", "店铺商品", "商品", "分页列出本店商品", true),
      new ToolDef("list_shop_low_stock", "低库存 SKU", "库存", "本店低于阈值的 SKU", true),
      new ToolDef("list_shop_reviews", "商品评价", "口碑", "本店收到的买家评价", true),
      new ToolDef("reply_shop_review", "回复评价", "口碑", "商家回复指定评价", false),
      new ToolDef("list_shop_banners", "店铺横幅", "运营", "本店 Banner 列表", true));

  private MerchantAgentToolCatalog() {}

  public static List<ToolDef> all() { return ALL; }

  public static Optional<ToolDef> find(String name) {
    return ALL.stream().filter(t -> t.name().equals(name)).findFirst();
  }

  public static boolean isKnown(String name) { return find(name).isPresent(); }
}
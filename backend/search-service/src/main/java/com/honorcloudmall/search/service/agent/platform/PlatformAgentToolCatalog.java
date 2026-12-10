package com.honorcloudmall.search.service.agent.platform;

import java.util.List;
import java.util.Optional;

public final class PlatformAgentToolCatalog {
  public record ToolDef(String name, String label, String category, String description, boolean defaultEnabled) {}

  private static final List<ToolDef> ALL = List.of(
      new ToolDef("platform_trade_stats", "交易大盘", "运营", "全站订单状态统计", true),
      new ToolDef("platform_robustness_stats", "补偿任务", "运维", "Outbox/支付补偿死信统计", true),
      new ToolDef("platform_list_orders", "全站订单", "订单", "分页查询平台订单", true),
      new ToolDef("platform_ship_order", "平台代发货", "订单", "管理员对订单执行发货", false),
      new ToolDef("platform_pending_products", "待审商品", "审核", "待平台审核的商品列表", true),
      new ToolDef("platform_audit_product", "商品审核", "审核", "通过或驳回商品上架", false),
      new ToolDef("platform_list_shops", "店铺列表", "审核", "平台全部店铺", true),
      new ToolDef("platform_audit_shop", "店铺审核", "审核", "更新店铺营业状态", false),
      new ToolDef("platform_list_aftersales", "售后单", "售后", "分页查看售后申请", true),
      new ToolDef("platform_approve_aftersale", "售后审批", "售后", "同意或拒绝售后", false),
      new ToolDef("platform_refund_aftersale", "执行退款", "售后", "对售后单退款", false),
      new ToolDef("platform_rebuild_search_index", "重建搜索索引", "运维", "全量导入商品到搜索", false));

  private PlatformAgentToolCatalog() {}

  public static List<ToolDef> all() { return ALL; }

  public static Optional<ToolDef> find(String name) {
    return ALL.stream().filter(t -> t.name().equals(name)).findFirst();
  }

  public static boolean isKnown(String name) { return find(name).isPresent(); }
}
package com.honorcloudmall.search.service.agent.platform;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.PlatformAftersaleAdminAgentClient;
import com.honorcloudmall.search.client.PlatformProductAdminAgentClient;
import com.honorcloudmall.search.client.PlatformTradeAdminAgentClient;
import com.honorcloudmall.search.client.dto.AgentAfterSaleWire;
import com.honorcloudmall.search.client.dto.AgentOrderWire;
import com.honorcloudmall.search.client.dto.AgentProductWire;
import com.honorcloudmall.search.client.dto.AgentRobustnessWire;
import com.honorcloudmall.search.client.dto.AgentShipRequest;
import com.honorcloudmall.search.client.dto.AgentShopWire;
import com.honorcloudmall.search.client.dto.AgentTradeStatsWire;
import com.honorcloudmall.search.service.ProductSearchService;
import com.honorcloudmall.search.service.agent.AgentExecutionContext;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class PlatformAgentToolExecutor {
  private final PlatformTradeAdminAgentClient tradeClient;
  private final PlatformProductAdminAgentClient productClient;
  private final PlatformAftersaleAdminAgentClient aftersaleClient;
  private final ProductSearchService productSearchService;
  private final PlatformAgentToolPermissionService permissionService;
  private final ObjectMapper objectMapper = new ObjectMapper();

  public PlatformAgentToolExecutor(
      PlatformTradeAdminAgentClient tradeClient,
      PlatformProductAdminAgentClient productClient,
      PlatformAftersaleAdminAgentClient aftersaleClient,
      ProductSearchService productSearchService,
      PlatformAgentToolPermissionService permissionService) {
    this.tradeClient = tradeClient;
    this.productClient = productClient;
    this.aftersaleClient = aftersaleClient;
    this.productSearchService = productSearchService;
    this.permissionService = permissionService;
  }

  public String execute(String toolName, String argumentsJson, Long userId) {
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "请先登录");
    }
    permissionService.assertAllowed(userId, toolName);
    JsonNode args = parseArgs(argumentsJson);
    return switch (toolName) {
      case "platform_trade_stats" -> tradeStats();
      case "platform_robustness_stats" -> robustness();
      case "platform_list_orders" -> listOrders(args);
      case "platform_ship_order" -> shipOrder(args);
      case "platform_pending_products" -> pendingProducts(args);
      case "platform_audit_product" -> auditProduct(args);
      case "platform_list_shops" -> listShops();
      case "platform_audit_shop" -> auditShop(args);
      case "platform_list_aftersales" -> listAftersales(args);
      case "platform_approve_aftersale" -> approveAftersale(args);
      case "platform_refund_aftersale" -> refundAftersale(args);
      case "platform_rebuild_search_index" -> rebuildIndex();
      default -> errorJson("未知工具: " + toolName);
    };
  }

  private String tradeStats() {
    AgentTradeStatsWire s = unwrap(tradeClient.stats(role()), "统计失败");
    return ok(Map.of(
        "orderCount", s.getOrderCount(),
        "createdCount", s.getCreatedCount(),
        "paidCount", s.getPaidCount(),
        "shippedCount", s.getShippedCount(),
        "completedCount", s.getCompletedCount()));
  }

  private String robustness() {
    AgentRobustnessWire r = unwrap(tradeClient.robustness(role()), "运维统计失败");
    return ok(Map.of("outboxDead", r.getOutboxDead(), "payPostDead", r.getPayPostDead()));
  }

  private String listOrders(JsonNode args) {
    String status = text(args, "status");
    int page = args.has("page") ? args.get("page").asInt(1) : 1;
    PageResult<AgentOrderWire> pr = unwrap(tradeClient.orders(role(), status, page, 10), "订单加载失败");
    return ok(Map.of("orders", slimOrders(pr)));
  }

  private String shipOrder(JsonNode args) {
    long orderId = args.get("orderId").asLong();
    AgentOrderWire o = unwrap(tradeClient.ship(
        role(),
        idem(),
        orderId,
        new AgentShipRequest(args.get("shippingCompany").asText(), args.get("trackingNo").asText())),
        "发货失败");
    return ok(Map.of("message", "平台已发货", "orderId", o.getId(), "status", o.getStatus()));
  }

  private String pendingProducts(JsonNode args) {
    int page = args.has("page") ? args.get("page").asInt(1) : 1;
    PageResult<AgentProductWire> pr = unwrap(productClient.pendingProducts(role(), page, 10), "待审商品加载失败");
    List<Map<String, Object>> rows = new ArrayList<>();
    if (pr.records() != null) {
      for (AgentProductWire p : pr.records()) {
        rows.add(Map.of("productId", p.getId(), "name", p.getName(), "status", p.getStatus()));
      }
    }
    return ok(Map.of("products", rows));
  }

  private String auditProduct(JsonNode args) {
    long productId = args.get("productId").asLong();
    boolean pass = args.get("pass").asBoolean();
    unwrap(productClient.auditProduct(role(), productId, pass), "审核失败");
    return ok(Map.of("message", pass ? "商品已通过" : "商品已驳回", "productId", productId));
  }

  private String listShops() {
    List<AgentShopWire> shops = unwrap(productClient.shops(role()), "店铺加载失败");
    List<Map<String, Object>> rows = new ArrayList<>();
    for (AgentShopWire s : shops) {
      rows.add(Map.of("shopId", s.getId(), "name", s.getName(), "status", s.getStatus()));
    }
    return ok(Map.of("shops", rows));
  }

  private String auditShop(JsonNode args) {
    long shopId = args.get("shopId").asLong();
    int status = args.get("status").asInt();
    unwrap(productClient.auditShop(role(), shopId, status), "店铺状态更新失败");
    return ok(Map.of("message", "店铺状态已更新", "shopId", shopId, "status", status));
  }

  private String listAftersales(JsonNode args) {
    String status = text(args, "status");
    int page = args.has("page") ? args.get("page").asInt(1) : 1;
    PageResult<AgentAfterSaleWire> pr = unwrap(aftersaleClient.requests(role(), status, page, 10), "售后加载失败");
    List<Map<String, Object>> rows = new ArrayList<>();
    if (pr.records() != null) {
      for (AgentAfterSaleWire a : pr.records()) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", a.getId());
        m.put("orderNo", a.getOrderNo());
        m.put("status", a.getStatus());
        m.put("reason", a.getReason());
        rows.add(m);
      }
    }
    return ok(Map.of("requests", rows));
  }

  private String approveAftersale(JsonNode args) {
    long id = args.get("id").asLong();
    boolean pass = args.get("pass").asBoolean();
    unwrap(aftersaleClient.approve(role(), id, pass), "审批失败");
    return ok(Map.of("message", pass ? "已同意售后" : "已拒绝售后", "id", id));
  }

  private String refundAftersale(JsonNode args) {
    long id = args.get("id").asLong();
    BigDecimal amount = null;
    if (args.has("amount") && !args.get("amount").isNull()) {
      amount = new BigDecimal(args.get("amount").asText());
    }
    unwrap(aftersaleClient.refund(role(), id, amount), "退款失败");
    return ok(Map.of("message", "退款已执行", "id", id));
  }

  private String rebuildIndex() {
    int count = productSearchService.importAll();
    return ok(Map.of("message", "搜索索引已重建", "imported", count));
  }

  private String role() {
    String r = AgentExecutionContext.get() != null ? AgentExecutionContext.get().role() : null;
    return r != null ? r : ServiceConstants.ROLE_ADMIN;
  }

  private List<Map<String, Object>> slimOrders(PageResult<AgentOrderWire> pr) {
    List<Map<String, Object>> out = new ArrayList<>();
    if (pr.records() == null) {
      return out;
    }
    for (AgentOrderWire o : pr.records()) {
      out.add(Map.of(
          "orderId", o.getId(),
          "orderNo", o.getOrderNo(),
          "status", o.getStatus(),
          "payAmount", o.getPayAmount()));
    }
    return out;
  }

  private JsonNode parseArgs(String json) {
    try {
      if (json == null || json.isBlank()) {
        return objectMapper.createObjectNode();
      }
      return objectMapper.readTree(json);
    } catch (Exception ex) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "工具参数不是合法 JSON");
    }
  }

  private static String text(JsonNode args, String field) {
    return args.has(field) && !args.get(field).isNull() ? args.get(field).asText() : null;
  }

  private static String idem() {
    return UUID.randomUUID().toString();
  }

  private <T> T unwrap(ApiResponse<T> resp, String fallback) {
    if (resp == null || resp.code() != 0) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, resp != null ? resp.message() : fallback);
    }
    return resp.data();
  }

  private String ok(Map<String, Object> map) {
    try {
      return objectMapper.writeValueAsString(map);
    } catch (Exception ex) {
      return "{\"ok\":true}";
    }
  }

  private String errorJson(String msg) {
    return "{\"error\":\"" + msg.replace("\"", "'") + "\"}";
  }
}
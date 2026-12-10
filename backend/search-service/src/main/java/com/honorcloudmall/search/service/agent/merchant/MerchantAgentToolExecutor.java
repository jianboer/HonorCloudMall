package com.honorcloudmall.search.service.agent.merchant;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.MerchantCatalogAgentClient;
import com.honorcloudmall.search.client.MerchantInventoryAgentClient;
import com.honorcloudmall.search.client.MerchantTradeAgentClient;
import com.honorcloudmall.search.client.dto.AgentMerchantStatsWire;
import com.honorcloudmall.search.client.dto.AgentOrderWire;
import com.honorcloudmall.search.client.dto.AgentProductWire;
import com.honorcloudmall.search.client.dto.AgentReviewWire;
import com.honorcloudmall.search.client.dto.AgentShipRequest;
import com.honorcloudmall.search.client.dto.AgentShopWire;
import com.honorcloudmall.search.client.dto.AgentSkuStockWire;
import com.honorcloudmall.search.service.agent.AgentExecutionContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MerchantAgentToolExecutor {
  private final MerchantCatalogAgentClient catalogClient;
  private final MerchantTradeAgentClient tradeClient;
  private final MerchantInventoryAgentClient inventoryClient;
  private final MerchantAgentToolPermissionService permissionService;
  private final ObjectMapper objectMapper = new ObjectMapper();

  public MerchantAgentToolExecutor(
      MerchantCatalogAgentClient catalogClient,
      MerchantTradeAgentClient tradeClient,
      MerchantInventoryAgentClient inventoryClient,
      MerchantAgentToolPermissionService permissionService) {
    this.catalogClient = catalogClient;
    this.tradeClient = tradeClient;
    this.inventoryClient = inventoryClient;
    this.permissionService = permissionService;
  }

  public String execute(String toolName, String argumentsJson, Long userId) {
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "请先登录");
    }
    permissionService.assertAllowed(userId, toolName);
    JsonNode args = parseArgs(argumentsJson);
    return switch (toolName) {
      case "list_my_shops" -> listShops();
      case "get_shop_dashboard" -> dashboard(args);
      case "list_shop_orders" -> listOrders(args);
      case "get_order_fulfillments" -> fulfillments(args);
      case "ship_shop_order" -> ship(args);
      case "list_shop_products" -> products(args);
      case "list_shop_low_stock" -> lowStock(args);
      case "list_shop_reviews" -> reviews(args);
      case "reply_shop_review" -> replyReview(args);
      case "list_shop_banners" -> banners(args);
      default -> errorJson("未知工具: " + toolName);
    };
  }

  private String listShops() {
    List<AgentShopWire> shops = unwrap(catalogClient.shops(uid(), role()), "店铺加载失败");
    List<Map<String, Object>> rows = new ArrayList<>();
    for (AgentShopWire s : shops) {
      rows.add(Map.of("shopId", s.getId(), "name", s.getName(), "status", s.getStatus()));
    }
    return ok(Map.of("shops", rows));
  }

  private String dashboard(JsonNode args) {
    Long shopId = resolveShopId(args);
    AgentMerchantStatsWire s = unwrap(tradeClient.stats(uid(), role(), shopId), "统计加载失败");
    Map<String, Object> m = new HashMap<>();
    m.put("shopId", shopId);
    m.put("orderCount", s.getOrderCount());
    m.put("waitShipCount", s.getWaitShipCount());
    m.put("paidCount", s.getPaidCount());
    m.put("completedCount", s.getCompletedCount());
    m.put("revenue", s.getRevenue());
    m.put("productSkuSold", s.getProductSkuSold());
    return ok(m);
  }

  private String listOrders(JsonNode args) {
    Long shopId = resolveShopId(args);
    String status = text(args, "status");
    int page = args.has("page") ? args.get("page").asInt(1) : 1;
    PageResult<AgentOrderWire> pr = unwrap(tradeClient.orders(uid(), role(), shopId, status, page, 10), "订单加载失败");
    return ok(Map.of("orders", slimOrders(pr)));
  }

  private String fulfillments(JsonNode args) {
    Long shopId = resolveShopId(args);
    long orderId = args.get("orderId").asLong();
    List<Map<String, Object>> list = unwrap(tradeClient.fulfillments(uid(), role(), shopId, orderId), "履约查询失败");
    return ok(Map.of("fulfillments", list));
  }

  private String ship(JsonNode args) {
    Long shopId = resolveShopId(args);
    long orderId = args.get("orderId").asLong();
    AgentOrderWire o = unwrap(tradeClient.ship(
        uid(),
        role(),
        idem(),
        shopId,
        orderId,
        new AgentShipRequest(args.get("shippingCompany").asText(), args.get("trackingNo").asText())),
        "发货失败");
    return ok(Map.of("message", "已发货", "orderId", o.getId(), "orderNo", o.getOrderNo(), "status", o.getStatus()));
  }

  private String products(JsonNode args) {
    Long shopId = resolveShopId(args);
    int page = args.has("page") ? args.get("page").asInt(1) : 1;
    PageResult<AgentProductWire> pr = unwrap(catalogClient.products(uid(), role(), shopId, page, 10), "商品加载失败");
    List<Map<String, Object>> rows = new ArrayList<>();
    if (pr.records() != null) {
      for (AgentProductWire p : pr.records()) {
        rows.add(Map.of("productId", p.getId(), "name", p.getName(), "status", p.getStatus(), "minPrice", p.getMinPrice()));
      }
    }
    return ok(Map.of("products", rows));
  }

  private String lowStock(JsonNode args) {
    Long shopId = resolveShopId(args);
    int threshold = args.has("threshold") ? args.get("threshold").asInt(10) : 10;
    List<AgentSkuStockWire> list = unwrap(inventoryClient.lowStock(uid(), role(), shopId, threshold, 30), "库存加载失败");
    List<Map<String, Object>> rows = new ArrayList<>();
    for (AgentSkuStockWire s : list) {
      rows.add(Map.of("skuId", s.getSkuId(), "available", s.getAvailable(), "locked", s.getLocked()));
    }
    return ok(Map.of("items", rows));
  }

  private String reviews(JsonNode args) {
    Long shopId = resolveShopId(args);
    List<AgentReviewWire> list = unwrap(catalogClient.reviews(uid(), role(), shopId), "评价加载失败");
    List<Map<String, Object>> rows = new ArrayList<>();
    for (AgentReviewWire r : list) {
      Map<String, Object> m = new HashMap<>();
      m.put("reviewId", r.getId());
      m.put("productId", r.getProductId());
      m.put("rating", r.getRating());
      m.put("content", r.getContent());
      m.put("merchantReply", r.getMerchantReply());
      rows.add(m);
    }
    return ok(Map.of("reviews", rows));
  }

  private String replyReview(JsonNode args) {
    Long shopId = resolveShopId(args);
    long reviewId = args.get("reviewId").asLong();
    String reply = args.get("reply").asText();
    unwrap(catalogClient.replyReview(uid(), role(), shopId, reviewId, Map.of("reply", reply)), "回复失败");
    return ok(Map.of("message", "已回复评价", "reviewId", reviewId));
  }

  private String banners(JsonNode args) {
    Long shopId = resolveShopId(args);
    List<Map<String, Object>> list = unwrap(catalogClient.banners(uid(), role(), shopId), "Banner 加载失败");
    return ok(Map.of("banners", list));
  }

  private Long resolveShopId(JsonNode args) {
    if (args.has("shopId") && !args.get("shopId").isNull()) {
      return args.get("shopId").asLong();
    }
    AgentExecutionContext.State ctx = AgentExecutionContext.get();
    if (ctx != null && ctx.shopId() != null) {
      return ctx.shopId();
    }
    List<AgentShopWire> shops = unwrap(catalogClient.shops(uid(), role()), "请先选择店铺");
    if (shops.isEmpty()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "没有可用店铺");
    }
    return shops.get(0).getId();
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

  private Long uid() {
    return AgentExecutionContext.get().userId();
  }

  private String role() {
    String r = AgentExecutionContext.get().role();
    return r != null ? r : ServiceConstants.ROLE_MERCHANT;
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
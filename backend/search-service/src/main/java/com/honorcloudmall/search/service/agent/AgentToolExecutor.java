package com.honorcloudmall.search.service.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.IdentityAgentClient;
import com.honorcloudmall.search.client.ProductAgentClient;
import com.honorcloudmall.search.client.TradeAgentClient;
import com.honorcloudmall.search.client.dto.AgentAddressWire;
import com.honorcloudmall.search.client.dto.AgentCartAddRequest;
import com.honorcloudmall.search.client.dto.AgentCreateOrderRequest;
import com.honorcloudmall.search.client.dto.AgentDirectOrderRequest;
import com.honorcloudmall.search.client.dto.AgentOrderDetailWire;
import com.honorcloudmall.search.client.dto.AgentOrderWire;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.service.ProductSearchService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class AgentToolExecutor {
  private final ProductSearchService productSearchService;
  private final TradeAgentClient tradeAgentClient;
  private final IdentityAgentClient identityAgentClient;
  private final ProductAgentClient productAgentClient;
  private final ObjectMapper objectMapper = new ObjectMapper();

  public AgentToolExecutor(
      ProductSearchService productSearchService,
      TradeAgentClient tradeAgentClient,
      IdentityAgentClient identityAgentClient,
      ProductAgentClient productAgentClient) {
    this.productSearchService = productSearchService;
    this.tradeAgentClient = tradeAgentClient;
    this.identityAgentClient = identityAgentClient;
    this.productAgentClient = productAgentClient;
  }

  public String execute(String toolName, String argumentsJson, Long userId) {
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "下单类工具须先登录");
    }
    JsonNode args = parseArgs(argumentsJson);
    return switch (toolName) {
      case "search_products" -> searchProducts(args);
      case "get_product_detail" -> getProductDetail(args);
      case "list_addresses" -> listAddresses(userId);
      case "list_cart" -> listCart(userId);
      case "add_to_cart" -> addToCart(userId, args);
      case "preview_cart_order" -> previewOrder(userId, args);
      case "create_order_from_cart" -> createOrder(userId, args);
      case "buy_now" -> buyNow(userId, args);
      case "list_orders" -> listOrders(userId, args);
      case "pay_order" -> payOrder(userId, args);
      default -> errorJson("未知工具: " + toolName);
    };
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

  private String searchProducts(JsonNode args) {
    String keyword = text(args, "keyword");
    BigDecimal maxPrice = decimal(args, "maxPrice");
    BigDecimal minPrice = decimal(args, "minPrice");
    int sort = args.has("sort") ? args.get("sort").asInt(0) : 0;
    int limit = args.has("limit") ? Math.min(10, args.get("limit").asInt(6)) : 6;
    PageResult<SearchProductIndex> page = productSearchService.search(
        keyword, null, null, null, minPrice, maxPrice, sort, 1, limit);
    List<Map<String, Object>> slim = new ArrayList<>();
    for (SearchProductIndex p : page.records()) {
      Map<String, Object> row = new HashMap<>();
      row.put("productId", p.getProductId());
      row.put("name", p.getName());
      row.put("minPrice", p.getMinPrice());
      row.put("salesCount", p.getSalesCount());
      slim.add(row);
    }
    return ok(Map.of("count", slim.size(), "products", slim));
  }

  private String getProductDetail(JsonNode args) {
    long productId = args.get("productId").asLong();
    var resp = unwrap(productAgentClient.productDetail(productId), "商品不存在");
    List<Map<String, Object>> skus = new ArrayList<>();
    if (resp.getSkus() != null) {
      resp.getSkus().forEach(s -> skus.add(Map.of(
          "skuId", s.getId(),
          "skuName", s.getSkuName(),
          "price", s.getPrice())));
    }
    return ok(Map.of(
        "productId", resp.getId(),
        "name", resp.getName(),
        "subtitle", resp.getSubtitle(),
        "minPrice", resp.getMinPrice(),
        "skus", skus));
  }

  private String listAddresses(Long userId) {
    var list = unwrap(identityAgentClient.listAddresses(userId), "地址加载失败");
    List<Map<String, Object>> out = new ArrayList<>();
    for (AgentAddressWire a : list) {
      out.add(Map.of(
          "addressId", a.getId(),
          "receiver", a.getReceiverName(),
          "phone", a.getReceiverPhone(),
          "full", a.getProvince() + a.getCity() + a.getDistrict() + a.getDetail(),
          "isDefault", a.getIsDefault() != null && a.getIsDefault() == 1));
    }
    return ok(Map.of("addresses", out));
  }

  private String listCart(Long userId) {
    var lines = unwrap(tradeAgentClient.cartDetails(userId), "购物车加载失败");
  List<Map<String, Object>> out = new ArrayList<>();
    for (var line : lines) {
      out.add(Map.of(
          "skuId", line.getSkuId(),
          "quantity", line.getQuantity(),
          "productName", line.getProductName(),
          "skuName", line.getSkuName(),
          "price", line.getPrice(),
          "valid", line.getValid() == null || line.getValid()));
    }
    return ok(Map.of("lines", out));
  }

  private String addToCart(Long userId, JsonNode args) {
    long skuId = args.get("skuId").asLong();
    int qty = args.has("quantity") ? args.get("quantity").asInt(1) : 1;
    unwrap(tradeAgentClient.addCart(userId, new AgentCartAddRequest(skuId, qty)), "加购失败");
    return ok(Map.of("message", "已加入购物车", "skuId", skuId, "quantity", qty));
  }

  private String previewOrder(Long userId, JsonNode args) {
    Long addressId = longOrNull(args, "addressId");
    addressId = resolveAddressId(userId, addressId);
    var preview = unwrap(tradeAgentClient.preview(userId, new AgentCreateOrderRequest(
        null, addressId, null, null, null)), "试算失败");
    return ok(Map.of(
        "payAmount", preview.getPayAmount(),
        "shippingFee", preview.getShippingFee(),
        "addressId", addressId));
  }

  private String createOrder(Long userId, JsonNode args) {
    Long addressId = longOrNull(args, "addressId");
    addressId = resolveAddressId(userId, addressId);
    String remark = text(args, "remark");
    AgentOrderDetailWire detail = unwrap(tradeAgentClient.createOrder(
        userId,
        idem(),
        new AgentCreateOrderRequest(null, addressId, remark, null, null)),
        "下单失败");
    return orderResult(detail, "购物车订单已创建");
  }

  private String buyNow(Long userId, JsonNode args) {
    long skuId = args.get("skuId").asLong();
    int qty = args.has("quantity") ? args.get("quantity").asInt(1) : 1;
    Long addressId = resolveAddressId(userId, longOrNull(args, "addressId"));
    AgentOrderDetailWire detail = unwrap(tradeAgentClient.directOrder(
        userId,
        idem(),
        new AgentDirectOrderRequest(skuId, qty, addressId, text(args, "remark"))),
        "立即购买失败");
    return orderResult(detail, "立即购买订单已创建");
  }

  private String listOrders(Long userId, JsonNode args) {
    String status = text(args, "status");
    int page = args.has("page") ? args.get("page").asInt(1) : 1;
    PageResult<AgentOrderWire> pr = unwrap(tradeAgentClient.orders(userId, status, page, 5), "订单列表失败");
    List<Map<String, Object>> out = new ArrayList<>();
    if (pr.records() != null) {
      for (AgentOrderWire o : pr.records()) {
        out.add(Map.of(
            "orderId", o.getId(),
            "orderNo", o.getOrderNo(),
            "status", o.getStatus(),
            "payAmount", o.getPayAmount()));
      }
    }
    return ok(Map.of("orders", out));
  }

  private String payOrder(Long userId, JsonNode args) {
    long orderId = args.get("orderId").asLong();
    AgentOrderWire paid = unwrap(tradeAgentClient.pay(userId, idem(), "MOCK", orderId), "支付失败");
    return ok(Map.of(
        "orderId", paid.getId(),
        "orderNo", paid.getOrderNo(),
        "status", paid.getStatus(),
        "message", "模拟支付成功"));
  }

  private Long resolveAddressId(Long userId, Long addressId) {
    if (addressId != null) {
      return addressId;
    }
    var list = unwrap(identityAgentClient.listAddresses(userId), "请先添加收货地址");
    if (list.isEmpty()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "没有收货地址，请先在「收货地址」页添加");
    }
    for (AgentAddressWire a : list) {
      if (a.getIsDefault() != null && a.getIsDefault() == 1) {
        return a.getId();
      }
    }
    return list.get(0).getId();
  }

  private String orderResult(AgentOrderDetailWire detail, String message) {
    AgentOrderWire o = detail.getOrder();
    return ok(Map.of(
        "message", message,
        "orderId", o.getId(),
        "orderNo", o.getOrderNo(),
        "status", o.getStatus(),
        "payAmount", o.getPayAmount(),
        "next", "可调用 pay_order 完成模拟支付"));
  }

  private static String idem() {
    return UUID.randomUUID().toString();
  }

  private static String text(JsonNode args, String field) {
    return args.has(field) && !args.get(field).isNull() ? args.get(field).asText() : null;
  }

  private static Long longOrNull(JsonNode args, String field) {
    return args.has(field) && !args.get(field).isNull() ? args.get(field).asLong() : null;
  }

  private static BigDecimal decimal(JsonNode args, String field) {
    if (!args.has(field) || args.get(field).isNull()) {
      return null;
    }
    return new BigDecimal(args.get(field).asText());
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
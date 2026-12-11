package com.honorcloudmall.search.service.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.IdentityAgentClient;
import com.honorcloudmall.search.client.ProductAgentClient;
import com.honorcloudmall.search.client.PromotionAgentClient;
import com.honorcloudmall.search.client.TradeAgentClient;
import com.honorcloudmall.search.client.dto.AgentAddressWire;
import com.honorcloudmall.search.client.dto.AgentCartAddRequest;
import com.honorcloudmall.search.client.dto.AgentCartUpdateRequest;
import com.honorcloudmall.search.client.dto.AgentCouponWire;
import com.honorcloudmall.search.client.dto.AgentCreateOrderRequest;
import com.honorcloudmall.search.client.dto.AgentDirectOrderRequest;
import com.honorcloudmall.search.client.dto.AgentFlashItemWire;
import com.honorcloudmall.search.client.dto.AgentFlashOrderRequest;
import com.honorcloudmall.search.client.dto.AgentLogisticsNodeWire;
import com.honorcloudmall.search.client.dto.AgentLogisticsWire;
import com.honorcloudmall.search.client.dto.AgentOrderDetailWire;
import com.honorcloudmall.search.client.dto.AgentOrderItemWire;
import com.honorcloudmall.search.client.dto.AgentOrderWire;
import com.honorcloudmall.search.client.dto.AgentSceneBundleItemWire;
import com.honorcloudmall.search.client.dto.AgentSceneBundleWire;
import com.honorcloudmall.search.client.dto.AgentSeckillOrderRequest;
import com.honorcloudmall.search.client.dto.AgentSeckillWire;
import com.honorcloudmall.search.client.dto.AgentSkuWire;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.dto.RecommendForYouResponse;
import com.honorcloudmall.search.dto.RecommendItemDto;
import com.honorcloudmall.search.service.ProductSearchService;
import com.honorcloudmall.search.service.ProfileRecommendService;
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
  private final ProfileRecommendService profileRecommendService;
  private final TradeAgentClient tradeAgentClient;
  private final IdentityAgentClient identityAgentClient;
  private final ProductAgentClient productAgentClient;
  private final PromotionAgentClient promotionAgentClient;
  private final AgentToolPermissionService permissionService;
  private final ObjectMapper objectMapper = new ObjectMapper();

  public AgentToolExecutor(
      ProductSearchService productSearchService,
      ProfileRecommendService profileRecommendService,
      TradeAgentClient tradeAgentClient,
      IdentityAgentClient identityAgentClient,
      ProductAgentClient productAgentClient,
      PromotionAgentClient promotionAgentClient,
      AgentToolPermissionService permissionService) {
    this.productSearchService = productSearchService;
    this.profileRecommendService = profileRecommendService;
    this.tradeAgentClient = tradeAgentClient;
    this.identityAgentClient = identityAgentClient;
    this.productAgentClient = productAgentClient;
    this.promotionAgentClient = promotionAgentClient;
    this.permissionService = permissionService;
  }

  public String execute(String toolName, String argumentsJson, Long userId) {
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "下单类工具须先登录");
    }
    permissionService.assertAllowed(userId, toolName);
    JsonNode args = parseArgs(argumentsJson);
    return switch (toolName) {
      case "search_products" -> searchProducts(args);
      case "recommend_by_profile" -> recommendByProfile(userId, args);
      case "get_product_detail" -> getProductDetail(args);
      case "get_sku_info" -> getSkuInfo(args);
      case "list_scene_bundles" -> listSceneBundles();
      case "list_flash_deals" -> listFlashDeals();
      case "list_seckill_deals" -> listSeckillDeals();
      case "list_store_coupons" -> listStoreCoupons();
      case "list_my_coupons" -> listMyCoupons(userId);
      case "claim_coupon" -> claimCoupon(userId, args);
      case "claim_flash_slot" -> claimFlashSlot(userId, args);
      case "claim_seckill_slot" -> claimSeckillSlot(userId, args);
      case "list_addresses" -> listAddresses(userId);
      case "list_cart" -> listCart(userId);
      case "get_cart_count" -> getCartCount(userId);
      case "add_to_cart" -> addToCart(userId, args);
      case "update_cart_item" -> updateCartItem(userId, args);
      case "remove_from_cart" -> removeFromCart(userId, args);
      case "preview_cart_order" -> previewOrder(userId, args);
      case "create_order_from_cart" -> createOrder(userId, args);
      case "buy_now" -> buyNow(userId, args);
      case "create_flash_order" -> createFlashOrder(userId, args);
      case "create_seckill_order" -> createSeckillOrder(userId, args);
      case "list_orders" -> listOrders(userId, args);
      case "get_order_detail" -> getOrderDetail(userId, args);
      case "track_order_logistics" -> trackLogistics(userId, args);
      case "cancel_order" -> cancelOrder(userId, args);
      case "confirm_order_receipt" -> confirmOrder(userId, args);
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

  private String recommendByProfile(Long userId, JsonNode args) {
    int limit = args.has("limit") ? Math.min(12, args.get("limit").asInt(8)) : 8;
    RecommendForYouResponse rec = profileRecommendService.recommendForYou(userId, limit);
    List<Map<String, Object>> slim = new ArrayList<>();
    for (RecommendItemDto item : rec.items()) {
      Map<String, Object> row = new HashMap<>();
      row.put("productId", item.productId());
      row.put("name", item.name());
      row.put("minPrice", item.minPrice());
      row.put("salesCount", item.salesCount());
      row.put("reason", item.reason());
      row.put("channel", item.channel());
      slim.add(row);
    }
    Map<String, Object> body = new HashMap<>();
    body.put("count", slim.size());
    body.put("products", slim);
    body.put("profileTags", rec.profileTags());
    body.put("relatedTags", rec.relatedTags());
    body.put("explanation", rec.explanation());
    return ok(body);
  }

  private String getSkuInfo(JsonNode args) {
    long skuId = args.get("skuId").asLong();
    AgentSkuWire sku = unwrap(productAgentClient.sku(skuId), "SKU 不存在");
    return ok(Map.of(
        "skuId", sku.getId(),
        "productId", sku.getProductId(),
        "skuName", sku.getSkuName(),
        "price", sku.getPrice()));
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

  private String listSceneBundles() {
    List<AgentSceneBundleWire> bundles = unwrap(productAgentClient.sceneBundles(), "场景套装加载失败");
    List<Map<String, Object>> out = new ArrayList<>();
    for (AgentSceneBundleWire b : bundles) {
      List<Map<String, Object>> items = new ArrayList<>();
      if (b.getItems() != null) {
        for (AgentSceneBundleItemWire it : b.getItems()) {
          items.add(Map.of(
              "skuId", it.getSkuId(),
              "productName", it.getProductName(),
              "quantity", it.getQuantity()));
        }
      }
      out.add(Map.of(
          "bundleId", b.getId(),
          "code", b.getCode(),
          "title", b.getTitle(),
          "bundlePrice", b.getBundlePrice(),
          "items", items));
    }
    return ok(Map.of("bundles", out));
  }

  private String listFlashDeals() {
    List<AgentFlashItemWire> list = unwrap(promotionAgentClient.flashOngoing(), "限时购加载失败");
    List<Map<String, Object>> out = new ArrayList<>();
    for (AgentFlashItemWire f : list) {
      out.add(Map.of(
          "flashItemId", f.getItemId(),
          "productId", f.getProductId(),
          "skuId", f.getSkuId(),
          "title", f.getPromotionTitle(),
          "flashPrice", f.getFlashPrice(),
          "stockLeft", f.getStockLeft()));
    }
    return ok(Map.of("deals", out));
  }

  private String listSeckillDeals() {
    List<AgentSeckillWire> list = unwrap(promotionAgentClient.seckillOngoing(), "秒杀活动加载失败");
    List<Map<String, Object>> out = new ArrayList<>();
    for (AgentSeckillWire s : list) {
      out.add(Map.of(
          "seckillActivityId", s.getId(),
          "skuId", s.getSkuId(),
          "title", s.getTitle(),
          "seckillPrice", s.getSeckillPrice(),
          "stockLeft", s.getStockLimit() != null && s.getSoldCount() != null
              ? Math.max(0, s.getStockLimit() - s.getSoldCount())
              : null));
    }
    return ok(Map.of("activities", out));
  }

  private String listStoreCoupons() {
    return ok(Map.of("coupons", slimCoupons(unwrap(promotionAgentClient.storeCoupons(), "优惠券加载失败"))));
  }

  private String listMyCoupons(Long userId) {
    return ok(Map.of("coupons", slimCoupons(unwrap(promotionAgentClient.myCoupons(userId), "我的优惠券加载失败"))));
  }

  private String claimCoupon(Long userId, JsonNode args) {
    String code = args.get("code").asText();
    unwrap(promotionAgentClient.claimCoupon(userId, idem(), code), "领取失败");
    return ok(Map.of("message", "优惠券已领取", "code", code));
  }

  private String claimFlashSlot(Long userId, JsonNode args) {
    long itemId = args.get("flashItemId").asLong();
    unwrap(promotionAgentClient.claimFlash(userId, idem(), itemId), "限时购资格领取失败");
    return ok(Map.of("message", "已获得限时购资格", "flashItemId", itemId, "next", "可调用 create_flash_order"));
  }

  private String claimSeckillSlot(Long userId, JsonNode args) {
    long activityId = args.has("seckillActivityId")
        ? args.get("seckillActivityId").asLong()
        : args.get("activityId").asLong();
    unwrap(promotionAgentClient.claimSeckill(userId, idem(), activityId), "秒杀资格领取失败");
    return ok(Map.of("message", "已获得秒杀资格", "seckillActivityId", activityId, "next", "可调用 create_seckill_order"));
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

  private String getCartCount(Long userId) {
    Integer count = unwrap(tradeAgentClient.cartCount(userId), "购物车加载失败");
    return ok(Map.of("count", count != null ? count : 0));
  }

  private String addToCart(Long userId, JsonNode args) {
    long skuId = args.get("skuId").asLong();
    int qty = args.has("quantity") ? args.get("quantity").asInt(1) : 1;
    unwrap(tradeAgentClient.addCart(userId, new AgentCartAddRequest(skuId, qty)), "加购失败");
    return ok(Map.of("message", "已加入购物车", "skuId", skuId, "quantity", qty));
  }

  private String updateCartItem(Long userId, JsonNode args) {
    long skuId = args.get("skuId").asLong();
    int qty = args.get("quantity").asInt();
    if (qty <= 0) {
      unwrap(tradeAgentClient.removeCart(userId, skuId), "更新购物车失败");
      return ok(Map.of("message", "已从购物车移除", "skuId", skuId));
    }
    unwrap(tradeAgentClient.updateCart(userId, new AgentCartUpdateRequest(skuId, qty)), "更新购物车失败");
    return ok(Map.of("message", "购物车数量已更新", "skuId", skuId, "quantity", qty));
  }

  private String removeFromCart(Long userId, JsonNode args) {
    long skuId = args.get("skuId").asLong();
    unwrap(tradeAgentClient.removeCart(userId, skuId), "移除失败");
    return ok(Map.of("message", "已移出购物车", "skuId", skuId));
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

  private String createFlashOrder(Long userId, JsonNode args) {
    long flashItemId = args.get("flashItemId").asLong();
    Long addressId = resolveAddressId(userId, longOrNull(args, "addressId"));
    AgentOrderDetailWire detail = unwrap(tradeAgentClient.flashOrder(
        userId,
        idem(),
        new AgentFlashOrderRequest(flashItemId, addressId, text(args, "remark"))),
        "限时购下单失败");
    return orderResult(detail, "限时购订单已创建");
  }

  private String createSeckillOrder(Long userId, JsonNode args) {
    long activityId = args.get("seckillActivityId").asLong();
    Long addressId = resolveAddressId(userId, longOrNull(args, "addressId"));
    AgentOrderDetailWire detail = unwrap(tradeAgentClient.seckillOrder(
        userId,
        idem(),
        new AgentSeckillOrderRequest(activityId, addressId, text(args, "remark"))),
        "秒杀下单失败");
    return orderResult(detail, "秒杀订单已创建");
  }

  private String listOrders(Long userId, JsonNode args) {
    String status = text(args, "status");
    String keyword = text(args, "keyword");
    int page = args.has("page") ? args.get("page").asInt(1) : 1;
    PageResult<AgentOrderWire> pr = unwrap(tradeAgentClient.orders(userId, status, keyword, page, 5), "订单列表失败");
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

  private String getOrderDetail(Long userId, JsonNode args) {
    long orderId = args.get("orderId").asLong();
    AgentOrderDetailWire detail = unwrap(tradeAgentClient.orderDetail(userId, orderId), "订单不存在");
    return ok(formatOrderDetail(detail));
  }

  private String trackLogistics(Long userId, JsonNode args) {
    long orderId = args.get("orderId").asLong();
    AgentLogisticsWire log = unwrap(tradeAgentClient.logistics(userId, orderId), "暂无物流信息");
    List<Map<String, Object>> nodes = new ArrayList<>();
    if (log.getNodes() != null) {
      for (AgentLogisticsNodeWire n : log.getNodes()) {
        nodes.add(Map.of(
            "time", n.getTime(),
            "location", n.getLocation(),
            "description", n.getDescription()));
      }
    }
    return ok(Map.of(
        "shippingCompany", log.getShippingCompany(),
        "trackingNo", log.getTrackingNo(),
        "nodes", nodes));
  }

  private String cancelOrder(Long userId, JsonNode args) {
    long orderId = args.get("orderId").asLong();
    AgentOrderWire o = unwrap(tradeAgentClient.cancelOrder(userId, orderId), "取消失败");
    return ok(Map.of(
        "message", "订单已取消",
        "orderId", o.getId(),
        "orderNo", o.getOrderNo(),
        "status", o.getStatus()));
  }

  private String confirmOrder(Long userId, JsonNode args) {
    long orderId = args.get("orderId").asLong();
    AgentOrderWire o = unwrap(tradeAgentClient.confirmOrder(userId, orderId), "确认收货失败");
    return ok(Map.of(
        "message", "已确认收货",
        "orderId", o.getId(),
        "orderNo", o.getOrderNo(),
        "status", o.getStatus()));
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
    Map<String, Object> body = new HashMap<>(formatOrderDetail(detail));
    body.put("message", message);
    body.put("next", "若已授权 pay_order，可代用户模拟支付");
    return ok(body);
  }

  private Map<String, Object> formatOrderDetail(AgentOrderDetailWire detail) {
    AgentOrderWire o = detail.getOrder();
    List<Map<String, Object>> items = new ArrayList<>();
    if (detail.getItems() != null) {
      for (AgentOrderItemWire it : detail.getItems()) {
        items.add(Map.of(
            "skuId", it.getSkuId(),
            "productName", it.getProductName(),
            "skuName", it.getSkuName(),
            "price", it.getPrice(),
            "quantity", it.getQuantity()));
      }
    }
    Map<String, Object> map = new HashMap<>();
    map.put("orderId", o.getId());
    map.put("orderNo", o.getOrderNo());
    map.put("status", o.getStatus());
    map.put("payAmount", o.getPayAmount());
    map.put("items", items);
    return map;
  }

  private List<Map<String, Object>> slimCoupons(List<AgentCouponWire> list) {
    List<Map<String, Object>> out = new ArrayList<>();
    if (list == null) {
      return out;
    }
    for (AgentCouponWire c : list) {
      Map<String, Object> row = new HashMap<>();
      row.put("code", c.getCode());
      row.put("title", c.getTitle());
      row.put("discountAmount", c.getDiscountAmount());
      row.put("minAmount", c.getMinAmount());
      out.add(row);
    }
    return out;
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
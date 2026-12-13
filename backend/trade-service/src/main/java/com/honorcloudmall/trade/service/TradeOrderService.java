package com.honorcloudmall.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.constants.OrderStatus;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.id.SnowflakeIdGenerator;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.mq.MqTopics;
import com.honorcloudmall.common.redis.IdempotentService;
import com.honorcloudmall.common.redis.RedisLockService;
import com.honorcloudmall.trade.client.IdentityClient;
import com.honorcloudmall.trade.client.InventoryClient;
import com.honorcloudmall.trade.client.ProductClient;
import com.honorcloudmall.trade.client.PointsClient;
import com.honorcloudmall.trade.client.ProductInternalClient;
import com.honorcloudmall.trade.client.PromotionClient;
import com.honorcloudmall.trade.client.WalletClient;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteRequest;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteResponse;
import com.honorcloudmall.trade.client.dto.DeductStockRequest;
import com.honorcloudmall.trade.client.dto.RemoteAddress;
import com.honorcloudmall.trade.client.dto.RemoteProductDetail;
import com.honorcloudmall.trade.client.dto.RemoteSku;
import com.honorcloudmall.trade.client.dto.RemoteStock;
import com.honorcloudmall.trade.client.dto.FlashOrderContext;
import com.honorcloudmall.trade.client.dto.SeckillOrderContext;
import com.honorcloudmall.trade.domain.CartItem;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.domain.OrderFulfillment;
import com.honorcloudmall.trade.domain.OrderItem;
import com.honorcloudmall.trade.domain.OrderStatusLog;
import com.honorcloudmall.trade.domain.OutboxMessage;
import com.honorcloudmall.trade.domain.PaymentRecord;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.trade.dto.AftersaleEligibilityDto;
import com.honorcloudmall.trade.dto.CartLineDto;
import com.honorcloudmall.trade.dto.CreateOrderRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.honorcloudmall.trade.dto.DeliveryConflictRequest;
import com.honorcloudmall.trade.dto.DeliveryConflictResult;
import com.honorcloudmall.trade.dto.DeliverySlotDto;
import com.honorcloudmall.trade.dto.DirectOrderRequest;
import com.honorcloudmall.trade.dto.DuplicateCheckRequest;
import com.honorcloudmall.trade.dto.DuplicateCheckResult;
import com.honorcloudmall.trade.dto.DuplicateHitDto;
import com.honorcloudmall.trade.dto.LogisticsNodeDto;
import com.honorcloudmall.trade.dto.LogisticsTraceDto;
import com.honorcloudmall.trade.dto.OrderConsultSnapshotDto;
import com.honorcloudmall.trade.dto.MerchantStatsDto;
import com.honorcloudmall.trade.dto.OrderDetailDto;
import com.honorcloudmall.trade.dto.OrderPreviewDto;
import com.honorcloudmall.trade.dto.GroupBuyOrderRequest;
import com.honorcloudmall.trade.dto.FlashOrderRequest;
import com.honorcloudmall.trade.dto.SeckillOrderRequest;
import com.honorcloudmall.trade.dto.SpecSwapInfoDto;
import com.honorcloudmall.trade.dto.SpecSwapOptionDto;
import com.honorcloudmall.trade.dto.SwapSpecRequest;
import com.honorcloudmall.trade.client.dto.GroupBuyOrderContext;
import com.honorcloudmall.trade.dto.ShipOrderRequest;
import com.honorcloudmall.trade.dto.RobustnessStatsDto;
import com.honorcloudmall.trade.dto.TradeStatsDto;
import com.honorcloudmall.trade.support.LogisticsGeoResolver;
import com.honorcloudmall.trade.mapper.CartItemMapper;
import com.honorcloudmall.trade.mapper.OrderFulfillmentMapper;
import com.honorcloudmall.trade.mapper.OrderItemMapper;
import com.honorcloudmall.trade.mapper.OrderMapper;
import com.honorcloudmall.trade.mapper.OrderStatusLogMapper;
import com.honorcloudmall.trade.mapper.OutboxMessageMapper;
import com.honorcloudmall.trade.mapper.PaymentRecordMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TradeOrderService {
  private static final BigDecimal SHIPPING_PER_SHOP = new BigDecimal("8.00");
  private static final int POINTS_PER_YUAN = 100;
  private static final int ORDER_EXPIRE_MINUTES = 30;
  private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("99.00");
  private static final BigDecimal FLEX_DELIVERY_DISCOUNT = new BigDecimal("3.00");
  private static final int MAX_CART_LINE_QTY = 99;
  /** 重复下单雷达：回看天数 */
  private static final int DUPLICATE_LOOKBACK_DAYS = 14;
  /** 规格后悔锁：支付后短窗口（分钟），且必须未发货 */
  private static final int SPEC_SWAP_WINDOW_MINUTES = 30;
  private static final int ETA_NORMAL_DAYS = 2;
  private static final int ETA_FLEX_DAYS = 4;

  private final CartItemMapper cartItemMapper;
  private final OrderMapper orderMapper;
  private final OrderItemMapper orderItemMapper;
  private final OrderStatusLogMapper statusLogMapper;
  private final OrderFulfillmentMapper fulfillmentMapper;
  private final OutboxMessageMapper outboxMapper;
  private final ProductClient productClient;
  private final InventoryClient inventoryClient;
  private final PromotionClient promotionClient;
  private final IdentityClient identityClient;
  private final PointsClient pointsClient;
  private final ProductInternalClient productInternalClient;
  private final IdempotentService idempotentService;
  private final WalletClient walletClient;
  private final PaymentRecordMapper paymentRecordMapper;
  private final InvoiceService invoiceService;
  private final PayPostTaskService payPostTaskService;
  private final RedisLockService redisLockService;
  private final TradeInService tradeInService;

  public TradeOrderService(
      CartItemMapper cartItemMapper,
      OrderMapper orderMapper,
      OrderItemMapper orderItemMapper,
      OrderStatusLogMapper statusLogMapper,
      OrderFulfillmentMapper fulfillmentMapper,
      OutboxMessageMapper outboxMapper,
      ProductClient productClient,
      InventoryClient inventoryClient,
      PromotionClient promotionClient,
      IdentityClient identityClient,
      PointsClient pointsClient,
      ProductInternalClient productInternalClient,
      IdempotentService idempotentService,
      WalletClient walletClient,
      PaymentRecordMapper paymentRecordMapper,
      InvoiceService invoiceService,
      PayPostTaskService payPostTaskService,
      RedisLockService redisLockService,
      TradeInService tradeInService) {
    this.cartItemMapper = cartItemMapper;
    this.orderMapper = orderMapper;
    this.orderItemMapper = orderItemMapper;
    this.statusLogMapper = statusLogMapper;
    this.fulfillmentMapper = fulfillmentMapper;
    this.outboxMapper = outboxMapper;
    this.productClient = productClient;
    this.inventoryClient = inventoryClient;
    this.promotionClient = promotionClient;
    this.identityClient = identityClient;
    this.pointsClient = pointsClient;
    this.productInternalClient = productInternalClient;
    this.idempotentService = idempotentService;
    this.walletClient = walletClient;
    this.paymentRecordMapper = paymentRecordMapper;
    this.invoiceService = invoiceService;
    this.payPostTaskService = payPostTaskService;
    this.redisLockService = redisLockService;
    this.tradeInService = tradeInService;
  }

  public void addCart(Long userId, Long skuId, int quantity) {
    ensureCartQuantity(quantity);
    CartItem existing = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
        .eq(CartItem::getUserId, userId).eq(CartItem::getSkuId, skuId));
    if (existing == null) {
      CartItem item = new CartItem();
      item.setUserId(userId);
      item.setSkuId(skuId);
      item.setQuantity(quantity);
      cartItemMapper.insert(item);
    } else {
      int next = existing.getQuantity() + quantity;
      if (next > MAX_CART_LINE_QTY) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "单 SKU 购物车数量不能超过 " + MAX_CART_LINE_QTY);
      }
      existing.setQuantity(next);
      cartItemMapper.updateById(existing);
    }
  }

  public void updateCart(Long userId, Long skuId, int quantity) {
    ensureCartQuantity(quantity);
    CartItem existing = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
        .eq(CartItem::getUserId, userId).eq(CartItem::getSkuId, skuId));
    if (existing == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "购物车条目不存在");
    }
    existing.setQuantity(quantity);
    cartItemMapper.updateById(existing);
  }

  public void removeCart(Long userId, Long skuId) {
    cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
        .eq(CartItem::getUserId, userId).eq(CartItem::getSkuId, skuId));
  }

  public void mergeCart(Long userId, List<com.honorcloudmall.trade.dto.CartAddRequest> lines) {
    if (lines == null) {
      return;
    }
    for (var line : lines) {
      if (line.skuId() != null && line.quantity() != null) {
        addCart(userId, line.skuId(), line.quantity());
      }
    }
  }

  public List<CartItem> cart(Long userId) {
    return cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
  }

  public int cartCount(Long userId) {
    return cart(userId).stream().mapToInt(CartItem::getQuantity).sum();
  }

  public List<CartLineDto> cartDetails(Long userId) {
    List<CartLineDto> lines = new ArrayList<>();
    for (CartItem item : cart(userId)) {
      try {
        RemoteSku sku = unwrap(productClient.getSku(item.getSkuId()), "商品服务不可用");
        RemoteProductDetail product = unwrap(productClient.getProduct(sku.getProductId()), "商品信息不可用");
        RemoteStock stock = unwrap(inventoryClient.getStock(item.getSkuId()), "库存服务不可用");
        boolean valid = stock.getAvailable() >= item.getQuantity();
        String reason = valid ? null : "库存不足";
        lines.add(new CartLineDto(
            item.getSkuId(), item.getQuantity(), sku.getSkuName(), sku.getPrice(), product.getName(), valid, reason));
      } catch (BusinessException ex) {
        lines.add(new CartLineDto(item.getSkuId(), item.getQuantity(), null, null, null, false, ex.getMessage()));
      }
    }
    return lines;
  }

  /** 结算试算（运费/满减/券/积分），与下单逻辑一致但不落库 */
  public OrderPreviewDto previewOrder(Long userId, CreateOrderRequest request) {
    if (request == null) {
      request = emptyCreateRequest();
    }
    List<CartLineDto> details = cartDetails(userId);
    if (request.skuIds() != null && !request.skuIds().isEmpty()) {
      Set<Long> picked = new HashSet<>(request.skuIds());
      details = details.stream().filter(d -> picked.contains(d.skuId())).toList();
    }
    if (details.isEmpty()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请选择要结算的商品");
    }
    for (CartLineDto line : details) {
      if (!line.valid()) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "购物车存在失效商品：" + line.invalidReason());
      }
    }
    BigDecimal goodsTotal = BigDecimal.ZERO;
    Set<Long> shopIds = new HashSet<>();
    for (CartLineDto line : details) {
      RemoteSku sku = unwrap(productClient.getSku(line.skuId()), "商品服务不可用");
      RemoteStock stock = unwrap(inventoryClient.getStock(line.skuId()), "库存服务不可用");
      if (stock.getAvailable() < line.quantity()) {
        throw new BusinessException(ErrorCodes.CONFLICT, "SKU " + line.skuId() + " 库存不足");
      }
      RemoteProductDetail product = unwrap(productClient.getProduct(sku.getProductId()), "商品信息不可用");
      goodsTotal = goodsTotal.add(sku.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
      if (product.getShopId() != null) {
        shopIds.add(product.getShopId());
      }
    }
    BigDecimal couponDiscount = BigDecimal.ZERO;
    if (request.couponCode() != null && !request.couponCode().isBlank()) {
      ApplyCouponRemoteResponse applied = unwrap(promotionClient.apply(
          new ApplyCouponRemoteRequest(userId, request.couponCode(), goodsTotal)), "促销服务不可用");
      couponDiscount = applied.getDiscountAmount() != null ? applied.getDiscountAmount() : BigDecimal.ZERO;
    }
    BigDecimal afterCoupon = goodsTotal.subtract(couponDiscount).max(BigDecimal.ZERO);
    Map<String, Object> frReq = new HashMap<>();
    frReq.put("orderAmount", afterCoupon);
    BigDecimal fullReductionDiscount = unwrap(promotionClient.applyFullReduction(frReq), "满减服务不可用");
    if (fullReductionDiscount == null) {
      fullReductionDiscount = BigDecimal.ZERO;
    }
    BigDecimal goodsPay = afterCoupon.subtract(fullReductionDiscount).max(BigDecimal.ZERO);
    boolean freeShipping = goodsPay.compareTo(FREE_SHIPPING_THRESHOLD) >= 0;
    BigDecimal shippingFee = freeShipping
        ? BigDecimal.ZERO
        : SHIPPING_PER_SHOP.multiply(BigDecimal.valueOf(Math.max(shopIds.size(), 1)));
    BigDecimal flexDiscount = flexDiscountOf(request, shippingFee, freeShipping);
    shippingFee = shippingFee.subtract(flexDiscount).max(BigDecimal.ZERO);
    int pointsToUse = request.pointsToUse() != null ? Math.max(0, request.pointsToUse()) : 0;
    BigDecimal beforePoints = goodsPay.add(shippingFee);
    BigDecimal maxPointsDiscount = beforePoints.multiply(new BigDecimal("0.5"));
    BigDecimal pointsDiscount = BigDecimal.valueOf(pointsToUse)
        .divide(BigDecimal.valueOf(POINTS_PER_YUAN), 2, RoundingMode.DOWN);
    if (pointsDiscount.compareTo(maxPointsDiscount) > 0) {
      pointsToUse = maxPointsDiscount.multiply(BigDecimal.valueOf(POINTS_PER_YUAN)).intValue();
      pointsDiscount = BigDecimal.valueOf(pointsToUse).divide(BigDecimal.valueOf(POINTS_PER_YUAN), 2, RoundingMode.DOWN);
    }
    BigDecimal afterPoints = beforePoints.subtract(pointsDiscount).max(BigDecimal.ZERO);
    BigDecimal tradeInDiscount = tradeInService.consumeForOrder(userId, request.tradeInQuoteId(), afterPoints);
    BigDecimal payAmount = afterPoints.subtract(tradeInDiscount).max(BigDecimal.ZERO);
    BigDecimal gap = freeShipping
        ? BigDecimal.ZERO
        : FREE_SHIPPING_THRESHOLD.subtract(goodsPay).max(BigDecimal.ZERO);
    return new OrderPreviewDto(
        goodsTotal, couponDiscount, fullReductionDiscount, shippingFee, pointsDiscount, tradeInDiscount,
        payAmount, freeShipping, shopIds.size(), FREE_SHIPPING_THRESHOLD, gap, flexDiscount);
  }

  @Transactional
  public OrderDetailDto createFromCart(Long userId, CreateOrderRequest request, String idempotentKey) {
    requireIdempotentKey(idempotentKey, "下单");
    String idemScope = "trade:create:" + userId;
    Duration idemTtl = Duration.ofHours(24);
    if (idempotentKey != null && !idempotentKey.isBlank()) {
      String cached = idempotentService.getStoredResult(idemScope, idempotentKey);
      if (cached != null) {
        Long orderId = Long.valueOf(cached);
        Order order = orderMapper.selectById(orderId);
        if (order != null) {
          return new OrderDetailDto(order, orderItems(orderId));
        }
      }
      if (!idempotentService.accept(idemScope, idempotentKey, idemTtl)) {
        String retry = idempotentService.getStoredResult(idemScope, idempotentKey);
        if (retry != null) {
          Long orderId = Long.valueOf(retry);
          Order order = orderMapper.selectById(orderId);
          if (order != null) {
            return new OrderDetailDto(order, orderItems(orderId));
          }
        }
        throw new BusinessException(ErrorCodes.CONFLICT, "请勿重复提交订单");
      }
    }
    String createLockKey = "trade:create-lock:" + userId;
    String createLockToken = redisLockService.tryLock(createLockKey, Duration.ofSeconds(45));
    if (createLockToken == null) {
      throw new BusinessException(ErrorCodes.CONFLICT, "正在创建订单，请稍候");
    }
    try {
    if (request == null) {
      request = emptyCreateRequest();
    }
    List<CartLineDto> details = cartDetails(userId);
    if (request.skuIds() != null && !request.skuIds().isEmpty()) {
      java.util.Set<Long> picked = new java.util.HashSet<>(request.skuIds());
      details = details.stream().filter(d -> picked.contains(d.skuId())).toList();
    }
    if (details.isEmpty()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请选择要结算的商品");
    }
    for (CartLineDto line : details) {
      if (!line.valid()) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "购物车存在失效商品：" + line.invalidReason());
      }
    }

    BigDecimal total = BigDecimal.ZERO;
    List<OrderItem> pendingItems = new ArrayList<>();
    Set<Long> shopIds = new HashSet<>();
    for (CartLineDto line : details) {
      RemoteSku sku = unwrap(productClient.getSku(line.skuId()), "商品服务不可用");
      RemoteStock stock = unwrap(inventoryClient.getStock(line.skuId()), "库存服务不可用");
      if (stock.getAvailable() < line.quantity()) {
        throw new BusinessException(ErrorCodes.CONFLICT, "SKU " + line.skuId() + " 库存不足");
      }
      RemoteProductDetail product = unwrap(productClient.getProduct(sku.getProductId()), "商品信息不可用");
      BigDecimal lineAmount = sku.getPrice().multiply(BigDecimal.valueOf(line.quantity()));
      total = total.add(lineAmount);
      OrderItem item = new OrderItem();
      item.setSkuId(line.skuId());
      item.setProductName(product.getName());
      item.setSkuName(sku.getSkuName());
      item.setPrice(sku.getPrice());
      item.setQuantity(line.quantity());
      item.setShopId(product.getShopId());
      pendingItems.add(item);
      if (product.getShopId() != null) {
        shopIds.add(product.getShopId());
      }
    }

    BigDecimal discount = BigDecimal.ZERO;
    String coupon = null;
    if (request.couponCode() != null && !request.couponCode().isBlank()) {
      ApplyCouponRemoteResponse applied = unwrap(promotionClient.apply(
          new ApplyCouponRemoteRequest(userId, request.couponCode(), total)), "促销服务不可用");
      discount = applied.getDiscountAmount();
      coupon = applied.getCode();
    }

    BigDecimal afterCoupon = total.subtract(discount).max(BigDecimal.ZERO);
    Map<String, Object> frReq = new HashMap<>();
    frReq.put("orderAmount", afterCoupon);
    BigDecimal fullReduction = unwrap(promotionClient.applyFullReduction(frReq), "满减服务不可用");
    if (fullReduction == null) {
      fullReduction = BigDecimal.ZERO;
    }
    discount = discount.add(fullReduction);
    BigDecimal goodsPay = afterCoupon.subtract(fullReduction).max(BigDecimal.ZERO);
    boolean freeShipping = goodsPay.compareTo(FREE_SHIPPING_THRESHOLD) >= 0;
    BigDecimal shippingFee = freeShipping
        ? BigDecimal.ZERO
        : SHIPPING_PER_SHOP.multiply(BigDecimal.valueOf(Math.max(shopIds.size(), 1)));
    BigDecimal flexDiscount = flexDiscountOf(request, shippingFee, freeShipping);
    shippingFee = shippingFee.subtract(flexDiscount).max(BigDecimal.ZERO);
    int pointsToUse = request.pointsToUse() != null ? Math.max(0, request.pointsToUse()) : 0;
    BigDecimal beforePoints = goodsPay.add(shippingFee);
    BigDecimal maxPointsDiscount = beforePoints.multiply(new BigDecimal("0.5"));
    BigDecimal pointsDiscount = BigDecimal.valueOf(pointsToUse)
        .divide(BigDecimal.valueOf(POINTS_PER_YUAN), 2, RoundingMode.DOWN);
    if (pointsDiscount.compareTo(maxPointsDiscount) > 0) {
      pointsToUse = maxPointsDiscount.multiply(BigDecimal.valueOf(POINTS_PER_YUAN)).intValue();
      pointsDiscount = BigDecimal.valueOf(pointsToUse).divide(BigDecimal.valueOf(POINTS_PER_YUAN), 2, RoundingMode.DOWN);
    }
    BigDecimal afterPoints = beforePoints.subtract(pointsDiscount).max(BigDecimal.ZERO);
    BigDecimal tradeInDiscount = tradeInService.consumeForOrder(userId, request.tradeInQuoteId(), afterPoints);
    BigDecimal pay = afterPoints.subtract(tradeInDiscount).max(BigDecimal.ZERO);

    Order order = new Order();
    order.setOrderNo(SnowflakeIdGenerator.nextOrderNo());
    order.setUserId(userId);
    order.setTotalAmount(total);
    order.setDiscountAmount(discount.add(pointsDiscount).add(tradeInDiscount).add(flexDiscount));
    order.setPayAmount(pay);
    order.setTradeInQuoteId(request.tradeInQuoteId());
    order.setTradeInDeduct(tradeInDiscount);
    order.setShippingFee(shippingFee);
    order.setPointsUsed(pointsToUse);
    order.setCouponCode(coupon);
    order.setStatus(OrderStatus.CREATED);
    order.setRemark(request.remark());
    order.setExpireAt(LocalDateTime.now().plusMinutes(ORDER_EXPIRE_MINUTES));
    order.setInvoiceTitle(request.invoiceTitle());
    order.setInvoiceTaxNo(request.invoiceTaxNo());
    applyCheckoutExtras(order, request, flexDiscount);
    applyAddress(order, userId, request.addressId());
    orderMapper.insert(order);
    logStatus(order.getId(), null, OrderStatus.CREATED, "buyer", "创建订单");
    tradeInService.bindQuoteToOrder(userId, request.tradeInQuoteId(), order.getId(), tradeInDiscount);

    if (pointsToUse > 0) {
      Map<String, Object> spendBody = new HashMap<>();
      spendBody.put("userId", userId);
      spendBody.put("delta", pointsToUse);
      spendBody.put("reason", "下单抵扣积分");
      spendBody.put("refNo", order.getOrderNo());
      unwrap(pointsClient.spend(spendBody), "积分扣减失败");
    }

    for (OrderItem item : pendingItems) {
      item.setOrderId(order.getId());
      orderItemMapper.insert(item);
    }
    for (Long shopId : shopIds) {
      OrderFulfillment ff = new OrderFulfillment();
      ff.setOrderId(order.getId());
      ff.setShopId(shopId);
      ff.setStatus("WAIT_SHIP");
      fulfillmentMapper.insert(ff);
    }
    if (coupon != null) {
      Map<String, Object> used = new HashMap<>();
      used.put("userId", userId);
      used.put("code", coupon);
      used.put("orderNo", order.getOrderNo());
      try {
        unwrap(promotionClient.markCouponUsed(used), "优惠券核销失败");
      } catch (RuntimeException ex) {
        payPostTaskService.enqueueCouponMark(order.getId(), userId, coupon, ex.getMessage());
      }
    }
    if (request.skuIds() != null && !request.skuIds().isEmpty()) {
      cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
          .eq(CartItem::getUserId, userId)
          .in(CartItem::getSkuId, request.skuIds()));
    } else {
      cartItemMapper.delete(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
    }
    OrderDetailDto result = new OrderDetailDto(order, pendingItems);
    if (idempotentKey != null && !idempotentKey.isBlank()) {
      idempotentService.storeResult(idemScope, idempotentKey, String.valueOf(order.getId()), idemTtl);
    }
    return result;
    } finally {
      redisLockService.unlock(createLockKey, createLockToken);
    }
  }

  @Transactional
  public OrderDetailDto createDirect(Long userId, DirectOrderRequest request, String idempotentKey) {
    if (request == null || request.skuId() == null || request.quantity() == null || request.quantity() <= 0) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "立即购买参数无效");
    }
    addCart(userId, request.skuId(), request.quantity());
    CreateOrderRequest body = new CreateOrderRequest(
        request.couponCode(), request.addressId(), request.remark(), request.pointsToUse(),
        request.invoiceTitle(), request.invoiceTaxNo(), java.util.List.of(request.skuId()),
        request.tradeInQuoteId(), null, null, null, null, null, null);
    return createFromCart(userId, body, idempotentKey);
  }

  private static CreateOrderRequest emptyCreateRequest() {
    return new CreateOrderRequest(
        null, null, null, null, null, null, null, null, null, null, null, null, null, null);
  }

  private static boolean isFlexDelivery(CreateOrderRequest request) {
    return request != null
        && request.deliveryPreference() != null
        && "FLEX".equalsIgnoreCase(request.deliveryPreference().trim());
  }

  private static BigDecimal flexDiscountOf(
      CreateOrderRequest request, BigDecimal shippingFee, boolean freeShipping) {
    if (freeShipping || shippingFee == null || shippingFee.compareTo(BigDecimal.ZERO) <= 0) {
      return BigDecimal.ZERO;
    }
    if (!isFlexDelivery(request)) {
      return BigDecimal.ZERO;
    }
    return shippingFee.min(FLEX_DELIVERY_DISCOUNT);
  }

  private static void applyCheckoutExtras(Order order, CreateOrderRequest request, BigDecimal flexDiscount) {
    boolean gift = request.giftMode() != null && request.giftMode();
    order.setGiftMode(gift ? 1 : 0);
    order.setGiftMessage(request.giftMessage());
    boolean hide = request.hidePriceOnReceipt() != null
        ? request.hidePriceOnReceipt()
        : gift;
    order.setHidePriceOnReceipt(hide ? 1 : 0);
    order.setDeliveryPreference(isFlexDelivery(request) ? "FLEX" : "NORMAL");
    order.setLateCompensation(request.lateCompensation() != null && request.lateCompensation() ? 1 : 0);
    order.setFlexDeliveryDiscount(flexDiscount != null ? flexDiscount : BigDecimal.ZERO);
    order.setPreferredDeliveryDate(parsePreferredDate(request != null ? request.preferredDeliveryDate() : null));
  }

  private static LocalDate parsePreferredDate(String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    try {
      LocalDate date = LocalDate.parse(raw.trim());
      LocalDate today = LocalDate.now();
      if (date.isBefore(today) || date.isAfter(today.plusDays(14))) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "期望送达日需在今天起 14 天内");
      }
      return date;
    } catch (BusinessException ex) {
      throw ex;
    } catch (Exception ex) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "期望送达日格式无效");
    }
  }

  @Transactional
  public OrderDetailDto createSeckillOrder(Long userId, SeckillOrderRequest request, String idempotentKey) {
    requireIdempotentKey(idempotentKey, "秒杀下单");
    if (request == null || request.seckillActivityId() == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "秒杀活动无效");
    }
    String idemScope = "trade:seckill:" + userId;
    Duration idemTtl = Duration.ofHours(24);
    if (!idempotentService.accept(idemScope, idempotentKey, idemTtl)) {
      String cached = idempotentService.getStoredResult(idemScope, idempotentKey);
      if (cached != null) {
        Order order = orderMapper.selectById(Long.valueOf(cached));
        if (order != null) {
          return new OrderDetailDto(order, orderItems(order.getId()));
        }
      }
      throw new BusinessException(ErrorCodes.CONFLICT, "请勿重复提交秒杀订单");
    }
    Map<String, Object> promoBody = new HashMap<>();
    promoBody.put("userId", userId);
    promoBody.put("activityId", request.seckillActivityId());
    SeckillOrderContext preview =
        unwrap(promotionClient.prepareSeckill(promoBody), "秒杀资格无效或已过期");
    RemoteSku sku = unwrap(productClient.getSku(preview.getSkuId()), "SKU 不存在");
    RemoteStock stock = unwrap(inventoryClient.getStock(preview.getSkuId()), "库存服务不可用");
    if (stock.getAvailable() < 1) {
      throw new BusinessException(ErrorCodes.CONFLICT, "商品库存不足");
    }
    SeckillOrderContext ctx =
        unwrap(promotionClient.consumeSeckill(promoBody), "秒杀核销失败");
    try {
    RemoteProductDetail product = unwrap(productClient.getProduct(sku.getProductId()), "商品信息不可用");
    BigDecimal linePrice = ctx.getSeckillPrice();
    BigDecimal pay = linePrice;
    BigDecimal shippingFee = pay.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
        ? BigDecimal.ZERO
        : SHIPPING_PER_SHOP;

    Order order = new Order();
    order.setOrderNo(SnowflakeIdGenerator.nextOrderNo());
    order.setUserId(userId);
    order.setTotalAmount(linePrice);
    order.setDiscountAmount(BigDecimal.ZERO);
    order.setPayAmount(pay.add(shippingFee));
    order.setShippingFee(shippingFee);
    order.setPointsUsed(0);
    order.setStatus(OrderStatus.CREATED);
    order.setRemark(request.remark() != null ? request.remark() : "SECKILL:" + ctx.getActivityId());
    order.setExpireAt(LocalDateTime.now().plusMinutes(ORDER_EXPIRE_MINUTES));
    applyAddress(order, userId, request.addressId());
    orderMapper.insert(order);
    logStatus(order.getId(), null, OrderStatus.CREATED, "buyer", "创建秒杀订单");

    OrderItem item = new OrderItem();
    item.setOrderId(order.getId());
    item.setSkuId(ctx.getSkuId());
    item.setProductName(product.getName());
    item.setSkuName(sku.getSkuName() != null ? sku.getSkuName() : ctx.getTitle());
    item.setPrice(linePrice);
    item.setQuantity(1);
    item.setShopId(product.getShopId());
    orderItemMapper.insert(item);

    if (product.getShopId() != null) {
      OrderFulfillment ff = new OrderFulfillment();
      ff.setOrderId(order.getId());
      ff.setShopId(product.getShopId());
      ff.setStatus("WAIT_SHIP");
      fulfillmentMapper.insert(ff);
    }
    OrderDetailDto result = new OrderDetailDto(order, List.of(item));
    idempotentService.storeResult(idemScope, idempotentKey, String.valueOf(order.getId()), idemTtl);
    notifyUser(userId, "秒杀订单已创建", "订单 " + order.getOrderNo() + " 请在 30 分钟内完成支付");
    return result;
    } catch (Exception ex) {
      try {
        promotionClient.rollbackSeckill(promoBody);
      } catch (Exception ignored) {
        // best-effort restore seckill claim
      }
      if (ex instanceof BusinessException be) {
        throw be;
      }
      throw new BusinessException(ErrorCodes.INTERNAL, ex.getMessage());
    }
  }

  @Transactional
  public OrderDetailDto createFlashOrder(Long userId, FlashOrderRequest request, String idempotentKey) {
    requireIdempotentKey(idempotentKey, "限时购下单");
    if (request == null || request.flashItemId() == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "限时购条目无效");
    }
    String idemScope = "trade:flash:" + userId;
    Duration idemTtl = Duration.ofHours(24);
    if (!idempotentService.accept(idemScope, idempotentKey, idemTtl)) {
      String cached = idempotentService.getStoredResult(idemScope, idempotentKey);
      if (cached != null) {
        Order order = orderMapper.selectById(Long.valueOf(cached));
        if (order != null) {
          return new OrderDetailDto(order, orderItems(order.getId()));
        }
      }
      throw new BusinessException(ErrorCodes.CONFLICT, "请勿重复提交限时购订单");
    }
    Map<String, Object> promoBody = new HashMap<>();
    promoBody.put("userId", userId);
    promoBody.put("flashItemId", request.flashItemId());
    FlashOrderContext preview =
        unwrap(promotionClient.prepareFlash(promoBody), "限时购资格无效或已过期");
    RemoteSku sku = unwrap(productClient.getSku(preview.getSkuId()), "SKU 不存在");
    RemoteStock stock = unwrap(inventoryClient.getStock(preview.getSkuId()), "库存服务不可用");
    if (stock.getAvailable() < 1) {
      throw new BusinessException(ErrorCodes.CONFLICT, "商品库存不足");
    }
    FlashOrderContext ctx =
        unwrap(promotionClient.consumeFlash(promoBody), "限时购核销失败");
    try {
    RemoteProductDetail product = unwrap(productClient.getProduct(sku.getProductId()), "商品信息不可用");
    BigDecimal linePrice = ctx.getFlashPrice();
    BigDecimal shippingFee = linePrice.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
        ? BigDecimal.ZERO
        : SHIPPING_PER_SHOP;
    BigDecimal pay = linePrice;

    Order order = new Order();
    order.setOrderNo(SnowflakeIdGenerator.nextOrderNo());
    order.setUserId(userId);
    order.setTotalAmount(linePrice);
    order.setDiscountAmount(BigDecimal.ZERO);
    order.setPayAmount(pay.add(shippingFee));
    order.setShippingFee(shippingFee);
    order.setPointsUsed(0);
    order.setStatus(OrderStatus.CREATED);
    order.setRemark(request.remark() != null ? request.remark() : "FLASH:" + ctx.getFlashItemId());
    order.setExpireAt(LocalDateTime.now().plusMinutes(ORDER_EXPIRE_MINUTES));
    applyAddress(order, userId, request.addressId());
    orderMapper.insert(order);
    logStatus(order.getId(), null, OrderStatus.CREATED, "buyer", "创建限时购订单");

    OrderItem item = new OrderItem();
    item.setOrderId(order.getId());
    item.setSkuId(ctx.getSkuId());
    item.setProductName(product.getName());
    item.setSkuName(sku.getSkuName() != null ? sku.getSkuName() : ctx.getTitle());
    item.setPrice(linePrice);
    item.setQuantity(1);
    item.setShopId(product.getShopId());
    orderItemMapper.insert(item);

    if (product.getShopId() != null) {
      OrderFulfillment ff = new OrderFulfillment();
      ff.setOrderId(order.getId());
      ff.setShopId(product.getShopId());
      ff.setStatus("WAIT_SHIP");
      fulfillmentMapper.insert(ff);
    }
    OrderDetailDto result = new OrderDetailDto(order, List.of(item));
    idempotentService.storeResult(idemScope, idempotentKey, String.valueOf(order.getId()), idemTtl);
    notifyUser(userId, "限时购订单已创建", "订单 " + order.getOrderNo() + " 请在 30 分钟内完成支付");
    return result;
    } catch (Exception ex) {
      try {
        promotionClient.rollbackFlash(promoBody);
      } catch (Exception ignored) {
        // best-effort restore flash claim
      }
      if (ex instanceof BusinessException be) {
        throw be;
      }
      throw new BusinessException(ErrorCodes.INTERNAL, ex.getMessage());
    }
  }

  @Transactional
  public OrderDetailDto createGroupBuyOrder(Long userId, GroupBuyOrderRequest request, String idempotentKey) {
    requireIdempotentKey(idempotentKey, "拼团下单");
    if (request == null || request.teamId() == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "拼团参数无效");
    }
    String idemScope = "trade:group:" + userId;
    Duration idemTtl = Duration.ofHours(24);
    if (!idempotentService.accept(idemScope, idempotentKey, idemTtl)) {
      String cached = idempotentService.getStoredResult(idemScope, idempotentKey);
      if (cached != null) {
        Order order = orderMapper.selectById(Long.valueOf(cached));
        if (order != null) {
          return new OrderDetailDto(order, orderItems(order.getId()));
        }
      }
      throw new BusinessException(ErrorCodes.CONFLICT, "请勿重复提交拼团订单");
    }
    Map<String, Object> consumeBody = new HashMap<>();
    consumeBody.put("userId", userId);
    consumeBody.put("teamId", request.teamId());
    GroupBuyOrderContext ctx = unwrap(promotionClient.consumeGroupBuy(consumeBody), "拼团未成团或您未参团");
    RemoteSku sku = unwrap(productClient.getSku(ctx.getSkuId()), "商品服务不可用");
    RemoteStock stock = unwrap(inventoryClient.getStock(ctx.getSkuId()), "库存服务不可用");
    if (stock.getAvailable() < 1) {
      throw new BusinessException(ErrorCodes.CONFLICT, "商品库存不足");
    }
    RemoteProductDetail product = unwrap(productClient.getProduct(sku.getProductId()), "商品信息不可用");
    BigDecimal linePrice = ctx.getGroupPrice();
    BigDecimal shippingFee = linePrice.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
        ? BigDecimal.ZERO
        : SHIPPING_PER_SHOP;

    Order order = new Order();
    order.setOrderNo(SnowflakeIdGenerator.nextOrderNo());
    order.setUserId(userId);
    order.setTotalAmount(linePrice);
    order.setDiscountAmount(BigDecimal.ZERO);
    order.setPayAmount(linePrice.add(shippingFee));
    order.setShippingFee(shippingFee);
    order.setPointsUsed(0);
    order.setStatus(OrderStatus.CREATED);
    order.setRemark(request.remark() != null ? request.remark() : "GROUP:" + ctx.getTeamId());
    order.setExpireAt(LocalDateTime.now().plusMinutes(ORDER_EXPIRE_MINUTES));
    applyAddress(order, userId, request.addressId());
    orderMapper.insert(order);
    logStatus(order.getId(), null, OrderStatus.CREATED, "buyer", "创建拼团订单");

    OrderItem item = new OrderItem();
    item.setOrderId(order.getId());
    item.setSkuId(ctx.getSkuId());
    item.setProductName(product.getName());
    item.setSkuName(sku.getSkuName() != null ? sku.getSkuName() : ctx.getTitle());
    item.setPrice(linePrice);
    item.setQuantity(1);
    item.setShopId(product.getShopId());
    orderItemMapper.insert(item);

    if (product.getShopId() != null) {
      OrderFulfillment ff = new OrderFulfillment();
      ff.setOrderId(order.getId());
      ff.setShopId(product.getShopId());
      ff.setStatus("WAIT_SHIP");
      fulfillmentMapper.insert(ff);
    }
    OrderDetailDto result = new OrderDetailDto(order, List.of(item));
    idempotentService.storeResult(idemScope, idempotentKey, String.valueOf(order.getId()), idemTtl);
    notifyUser(userId, "拼团订单已创建", "订单 " + order.getOrderNo() + " 请尽快支付拼团价");
    return result;
  }

  @Transactional
  public Order pay(Long userId, Long orderId, String idempotentKey, String payChannel) {
    requireIdempotentKey(idempotentKey, "支付");
    if (!idempotentService.accept("trade:pay:" + userId, idempotentKey, Duration.ofHours(24))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "支付请求重复");
    }
    return doPay(userId, orderId, payChannel);
  }

  @Transactional
  public Order payByOrderNo(String orderNo, String idempotentKey) {
    requireIdempotentKey(idempotentKey, "支付回调");
    if (!idempotentService.accept("trade:paycb", idempotentKey, Duration.ofHours(24))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "支付回调重复");
    }
    Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
    if (order == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    return doPay(order.getUserId(), order.getId(), "MOCK");
  }

  private Order doPay(Long userId, Long orderId, String payChannel) {
    Order order = requireUserOrder(userId, orderId);
    if (!OrderStatus.CREATED.equals(order.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "订单状态不可支付");
    }
    String channel = payChannel != null && !payChannel.isBlank() ? payChannel.toUpperCase() : "MOCK";
    boolean walletPaid = false;
    if ("WALLET".equals(channel)) {
      Map<String, Object> payBody = new HashMap<>();
      payBody.put("userId", userId);
      payBody.put("amount", order.getPayAmount());
      payBody.put("refNo", order.getOrderNo());
      unwrap(walletClient.pay(payBody), "余额支付失败");
      walletPaid = true;
    }
    List<OrderItem> items = orderItems(orderId);
    try {
      for (OrderItem item : items) {
        unwrap(inventoryClient.deduct(new DeductStockRequest(item.getSkuId(), item.getQuantity())), "库存扣减失败");
      }
    } catch (RuntimeException ex) {
      compensatingWalletRefund(userId, order, walletPaid);
      throw ex;
    }
    String from = order.getStatus();
    order.setStatus(OrderStatus.PAID);
    order.setPaidAt(LocalDateTime.now());
    orderMapper.updateById(order);
    logStatus(order.getId(), from, OrderStatus.PAID, "buyer", "支付成功");
    for (OrderItem item : items) {
      try {
        unwrap(productInternalClient.bumpSales(item.getSkuId(), item.getQuantity()), "销量更新失败");
      } catch (RuntimeException ex) {
        payPostTaskService.enqueueSalesBump(
            order.getId(), item.getSkuId(), item.getQuantity(), ex.getMessage());
      }
    }
    int points = order.getPayAmount().intValue();
    if (points > 0) {
      Map<String, Object> body = new HashMap<>();
      body.put("userId", userId);
      body.put("delta", points);
      body.put("reason", "订单支付赠送积分");
      body.put("refNo", order.getOrderNo());
      try {
        unwrap(pointsClient.earn(body), "积分发放失败");
      } catch (RuntimeException ex) {
        payPostTaskService.enqueuePointsEarn(order.getId(), userId, points, order.getOrderNo(), ex.getMessage());
      }
    }
    recordPayment(order, channel);
    try {
      invoiceService.createPendingIfNeeded(order);
    } catch (RuntimeException ex) {
      payPostTaskService.enqueueInvoicePending(order.getId(), ex.getMessage());
    }
    enqueueOrderPaid(order.getOrderNo());
    notifyUser(userId, "支付成功", "订单 " + order.getOrderNo() + " 已支付，等待商家发货");
    return order;
  }

  private void recordPayment(Order order, String channel) {
    PaymentRecord record = new PaymentRecord();
    record.setOrderNo(order.getOrderNo());
    record.setChannel(channel);
    record.setAmount(order.getPayAmount());
    record.setStatus("SUCCESS");
    record.setPaidAt(LocalDateTime.now());
    paymentRecordMapper.insert(record);
  }

  @Transactional
  public Order cancel(Long userId, Long orderId) {
    Order order = requireUserOrder(userId, orderId);
    String from = order.getStatus();
    if (OrderStatus.CREATED.equals(order.getStatus())) {
      refundPointsIfNeeded(order);
      order.setStatus(OrderStatus.CANCELLED);
      orderMapper.updateById(order);
      logStatus(order.getId(), from, OrderStatus.CANCELLED, "buyer", "用户取消");
      return order;
    }
    if (OrderStatus.PAID.equals(order.getStatus())) {
      order.setStatus(OrderStatus.REFUNDING);
      orderMapper.updateById(order);
      logStatus(order.getId(), from, OrderStatus.REFUNDING, "buyer", "已支付取消，进入退款流程");
      return order;
    }
    throw new BusinessException(ErrorCodes.CONFLICT, "当前状态不可取消");
  }

  @Transactional
  public void systemCancel(Long orderId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null || !OrderStatus.CREATED.equals(order.getStatus())) {
      return;
    }
    String from = order.getStatus();
    refundPointsIfNeeded(order);
    order.setStatus(OrderStatus.CANCELLED);
    orderMapper.updateById(order);
    logStatus(order.getId(), from, OrderStatus.CANCELLED, "system", "超时未支付自动取消");
    notifyUser(order.getUserId(), "订单已取消", "订单 " + order.getOrderNo() + " 超时未支付已自动取消");
  }

  @Transactional
  public Order confirmReceive(Long userId, Long orderId) {
    Order order = requireUserOrder(userId, orderId);
    if (!OrderStatus.SHIPPED.equals(order.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "订单未发货，无法确认收货");
    }
    String from = order.getStatus();
    order.setStatus(OrderStatus.COMPLETED);
    order.setCompletedAt(LocalDateTime.now());
    orderMapper.updateById(order);
    logStatus(order.getId(), from, OrderStatus.COMPLETED, "buyer", "确认收货");
    tradeInService.fulfillOnOrderCompleted(order);
    enqueueOrderCompleted(order);
    return order;
  }

  @Transactional
  public void systemConfirmReceive(Long orderId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null || !OrderStatus.SHIPPED.equals(order.getStatus())) {
      return;
    }
    if (order.getShippedAt() == null) {
      return;
    }
    String from = order.getStatus();
    order.setStatus(OrderStatus.COMPLETED);
    order.setCompletedAt(LocalDateTime.now());
    orderMapper.updateById(order);
    logStatus(order.getId(), from, OrderStatus.COMPLETED, "system", "超时自动确认收货");
    tradeInService.fulfillOnOrderCompleted(order);
    enqueueOrderCompleted(order);
    notifyUser(order.getUserId(), "订单已完成", "订单 " + order.getOrderNo() + " 已自动确认收货");
  }

  public PageResult<Order> listOrders(Long userId, String status, String keyword, int page, int size) {
    LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<Order>()
        .eq(Order::getUserId, userId).orderByDesc(Order::getId);
    if (status != null && !status.isBlank()) {
      qw.eq(Order::getStatus, status);
    }
    if (keyword != null && !keyword.isBlank()) {
      qw.like(Order::getOrderNo, keyword);
    }
    Page<Order> p = orderMapper.selectPage(new Page<>(page, size), qw);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  public AftersaleEligibilityDto checkAftersaleEligibility(Long userId, String orderNo) {
    Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
    if (order == null || !order.getUserId().equals(userId)) {
      return new AftersaleEligibilityDto(false, null, "订单不存在");
    }
    String st = order.getStatus();
    if (OrderStatus.CREATED.equals(st) || OrderStatus.CANCELLED.equals(st) || OrderStatus.REFUNDED.equals(st)) {
      return new AftersaleEligibilityDto(false, st, "当前订单状态不可申请售后");
    }
    if (!List.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.COMPLETED, OrderStatus.REFUNDING).contains(st)) {
      return new AftersaleEligibilityDto(false, st, "当前订单状态不可申请售后");
    }
    return new AftersaleEligibilityDto(true, st, "ok");
  }

  public OrderDetailDto detail(Long userId, Long orderId) {
    Order order = requireUserOrder(userId, orderId);
    return new OrderDetailDto(order, orderItems(orderId));
  }

  public OrderConsultSnapshotDto consultSnapshot(Long userId, Long orderId) {
    Order order = requireUserOrder(userId, orderId);
    String logisticsLatest = buildLogisticsLatest(userId, orderId, order);
    String receiver = (nullToEmpty(order.getReceiverName()) + " " + nullToEmpty(order.getReceiverPhone()) + " "
        + nullToEmpty(order.getReceiverAddress())).trim();
    return new OrderConsultSnapshotDto(
        order.getId(),
        order.getOrderNo(),
        order.getStatus(),
        order.getTrackingNo(),
        order.getShippingCompany(),
        logisticsLatest,
        receiver,
        order.getPayAmount());
  }

  private String buildLogisticsLatest(Long userId, Long orderId, Order order) {
    if (order.getTrackingNo() == null || order.getTrackingNo().isBlank()) {
      return "暂无物流单号";
    }
    try {
      LogisticsTraceDto trace = logistics(userId, orderId);
      if (trace.nodes() != null && !trace.nodes().isEmpty()) {
        LogisticsNodeDto last = trace.nodes().get(trace.nodes().size() - 1);
        return last.description() + "（" + last.location() + "）";
      }
    } catch (BusinessException ex) {
      return ex.getMessage();
    }
    return "物流信息查询中";
  }

  private static String nullToEmpty(String s) {
    return s != null ? s : "";
  }

  public List<OrderStatusLog> statusLogs(Long userId, Long orderId) {
    requireUserOrder(userId, orderId);
    return statusLogMapper.selectList(new LambdaQueryWrapper<OrderStatusLog>()
        .eq(OrderStatusLog::getOrderId, orderId).orderByAsc(OrderStatusLog::getId));
  }

  public PageResult<Order> adminList(String status, int page, int size) {
    LambdaQueryWrapper<Order> qw = adminOrderQuery(status);
    Page<Order> p = orderMapper.selectPage(new Page<>(page, size), qw);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  public String adminOrdersCsv(String status, int limit) {
    int capped = Math.min(Math.max(limit, 1), 5000);
    List<Order> rows = orderMapper.selectList(
        adminOrderQuery(status).last("LIMIT " + capped));
    StringBuilder sb = new StringBuilder();
    sb.append("orderNo,userId,status,totalAmount,payAmount,shippingFee,pointsUsed,couponCode,receiverName,receiverPhone,createdAt,paidAt\n");
    for (Order o : rows) {
      sb.append(csvCell(o.getOrderNo())).append(',')
          .append(o.getUserId()).append(',')
          .append(csvCell(o.getStatus())).append(',')
          .append(o.getTotalAmount()).append(',')
          .append(o.getPayAmount()).append(',')
          .append(o.getShippingFee() != null ? o.getShippingFee() : "0").append(',')
          .append(o.getPointsUsed() != null ? o.getPointsUsed() : "0").append(',')
          .append(csvCell(o.getCouponCode())).append(',')
          .append(csvCell(o.getReceiverName())).append(',')
          .append(csvCell(o.getReceiverPhone())).append(',')
          .append(o.getCreatedAt() != null ? o.getCreatedAt() : "").append(',')
          .append(o.getPaidAt() != null ? o.getPaidAt() : "").append('\n');
    }
    return sb.toString();
  }

  private static LambdaQueryWrapper<Order> adminOrderQuery(String status) {
    LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<Order>().orderByDesc(Order::getId);
    if (status != null && !status.isBlank()) {
      qw.eq(Order::getStatus, status);
    }
    return qw;
  }

  private static String csvCell(String value) {
    if (value == null) {
      return "";
    }
    if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
      return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    return value;
  }

  @Transactional
  public Order adminShip(Long orderId, ShipOrderRequest request, String idempotentKey) {
    requireIdempotentKey(idempotentKey, "发货");
    if (!idempotentService.accept("trade:ship:admin:" + orderId, idempotentKey, Duration.ofDays(7))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "发货请求重复");
    }
    Order order = orderMapper.selectById(orderId);
    if (order == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    if (!OrderStatus.PAID.equals(order.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "仅已支付订单可发货");
    }
    List<OrderFulfillment> fulfillments = fulfillments(orderId);
    LocalDateTime now = LocalDateTime.now();
    for (OrderFulfillment ff : fulfillments) {
      ff.setStatus("SHIPPED");
      ff.setShippingCompany(request.shippingCompany());
      ff.setTrackingNo(request.trackingNo());
      ff.setShippedAt(now);
      fulfillmentMapper.updateById(ff);
    }
    String from = order.getStatus();
    order.setStatus(OrderStatus.SHIPPED);
    order.setShippingCompany(request.shippingCompany());
    order.setTrackingNo(request.trackingNo());
    order.setShippedAt(now);
    orderMapper.updateById(order);
    logStatus(order.getId(), from, OrderStatus.SHIPPED, "admin", "商家发货");
    notifyUser(order.getUserId(), "订单已发货", "订单 " + order.getOrderNo() + " 已发货");
    return order;
  }

  public String merchantOrdersCsv(Long shopId, String status, int limit) {
    int capped = Math.min(Math.max(limit, 1), 5000);
    List<OrderItem> shopItems = orderItemMapper.selectList(
        new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getShopId, shopId).select(OrderItem::getOrderId));
    Set<Long> orderIds = shopItems.stream().map(OrderItem::getOrderId).collect(Collectors.toCollection(LinkedHashSet::new));
    if (orderIds.isEmpty()) {
      return "orderNo,userId,status,payAmount,createdAt\n";
    }
    LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<Order>().in(Order::getId, orderIds).orderByDesc(Order::getId);
    if (status != null && !status.isBlank()) {
      qw.eq(Order::getStatus, status);
    }
    List<Order> rows = orderMapper.selectList(qw.last("LIMIT " + capped));
    StringBuilder sb = new StringBuilder("orderNo,userId,status,payAmount,createdAt\n");
    for (Order o : rows) {
      sb.append(csvCell(o.getOrderNo())).append(',')
          .append(o.getUserId()).append(',')
          .append(csvCell(o.getStatus())).append(',')
          .append(o.getPayAmount()).append(',')
          .append(o.getCreatedAt() != null ? o.getCreatedAt() : "").append('\n');
    }
    return sb.toString();
  }

  public PageResult<Order> merchantOrders(Long shopId, String status, int page, int size) {
    List<OrderItem> shopItems = orderItemMapper.selectList(
        new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getShopId, shopId).select(OrderItem::getOrderId));
    Set<Long> orderIds = shopItems.stream().map(OrderItem::getOrderId).collect(Collectors.toCollection(LinkedHashSet::new));
    if (orderIds.isEmpty()) {
      return new PageResult<>(0, List.of());
    }
    LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<Order>().in(Order::getId, orderIds).orderByDesc(Order::getId);
    if (status != null && !status.isBlank()) {
      qw.eq(Order::getStatus, status);
    }
    Page<Order> p = orderMapper.selectPage(new Page<>(page, size), qw);
    return new PageResult<>(p.getTotal(), p.getRecords());
  }

  @Transactional
  public Order merchantShip(Long shopId, Long orderId, ShipOrderRequest request, String idempotentKey) {
    requireIdempotentKey(idempotentKey, "发货");
    if (!idempotentService.accept("trade:ship:m:" + shopId + ":" + orderId, idempotentKey, Duration.ofDays(7))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "发货请求重复");
    }
    Order order = orderMapper.selectById(orderId);
    if (order == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    if (!OrderStatus.PAID.equals(order.getStatus()) && !OrderStatus.SHIPPED.equals(order.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "订单状态不可发货");
    }
    boolean hasShopItem = orderItems(orderId).stream()
        .anyMatch(i -> shopId.equals(i.getShopId()));
    if (!hasShopItem) {
      throw new BusinessException(ErrorCodes.CONFLICT, "本店无此订单商品");
    }
    OrderFulfillment ff = fulfillmentMapper.selectOne(new LambdaQueryWrapper<OrderFulfillment>()
        .eq(OrderFulfillment::getOrderId, orderId).eq(OrderFulfillment::getShopId, shopId));
    if (ff == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "履约单不存在");
    }
    ff.setStatus("SHIPPED");
    ff.setShippingCompany(request.shippingCompany());
    ff.setTrackingNo(request.trackingNo());
    ff.setShippedAt(LocalDateTime.now());
    fulfillmentMapper.updateById(ff);
    boolean allShipped = fulfillments(orderId).stream().allMatch(f -> "SHIPPED".equals(f.getStatus()));
    if (allShipped) {
      String from = order.getStatus();
      order.setStatus(OrderStatus.SHIPPED);
      order.setShippingCompany(request.shippingCompany());
      order.setTrackingNo(request.trackingNo());
      order.setShippedAt(LocalDateTime.now());
      orderMapper.updateById(order);
      logStatus(order.getId(), from, OrderStatus.SHIPPED, "merchant", "全部店铺发货完成");
      notifyUser(order.getUserId(), "订单已发货", "订单 " + order.getOrderNo() + " 已全部发货");
    } else {
      logStatus(order.getId(), order.getStatus(), order.getStatus(), "merchant",
          "店铺 " + shopId + " 已发货，等待其他店铺");
    }
    return orderMapper.selectById(orderId);
  }

  public TradeStatsDto stats() {
    long total = orderMapper.selectCount(null);
    long created = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, OrderStatus.CREATED));
    long paid = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, OrderStatus.PAID));
    long shipped = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, OrderStatus.SHIPPED));
    long completed = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, OrderStatus.COMPLETED));
    return new TradeStatsDto(total, created, paid, shipped, completed);
  }

  public LogisticsTraceDto logistics(Long userId, Long orderId) {
    Order order = requireUserOrder(userId, orderId);
    if (order.getTrackingNo() == null || order.getTrackingNo().isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "订单尚未发货");
    }
    String company = order.getShippingCompany() != null ? order.getShippingCompany() : "顺丰";
    LocalDateTime base = order.getShippedAt() != null ? order.getShippedAt() : LocalDateTime.now();
    double[] origin = LogisticsGeoResolver.origin();
    double[] dest = LogisticsGeoResolver.destination(order.getReceiverAddress());
    double[] hub = LogisticsGeoResolver.hub(origin, dest);
    double originLat = origin[0];
    double originLng = origin[1];
    double hubLat = hub[0];
    double hubLng = hub[1];
    double destLat = dest[0];
    double destLng = dest[1];
    String destLabel = order.getReceiverAddress() != null && order.getReceiverAddress().length() > 8
        ? order.getReceiverAddress().substring(0, 8) + "…"
        : "目的地派送站";
    List<LogisticsNodeDto> nodes = List.of(
        new LogisticsNodeDto(base.toString(), "发货仓", "【" + company + "】已揽收", originLat, originLng),
        new LogisticsNodeDto(base.plusHours(4).toString(), "区域中转", "快件到达中转中心", hubLat, hubLng),
        new LogisticsNodeDto(base.plusHours(12).toString(), destLabel, "快件正在派送中", destLat, destLng));
    return new LogisticsTraceDto(company, order.getTrackingNo(), nodes, destLat, destLng, hubLat, hubLng);
  }

  public MerchantStatsDto merchantStats(Long shopId) {
    List<OrderItem> shopItems = orderItemMapper.selectList(
        new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getShopId, shopId));
    Set<Long> orderIds = shopItems.stream().map(OrderItem::getOrderId).collect(Collectors.toCollection(LinkedHashSet::new));
    if (orderIds.isEmpty()) {
      return new MerchantStatsDto(0, 0, 0, 0, BigDecimal.ZERO, 0);
    }
    List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>().in(Order::getId, orderIds));
    long paid = orders.stream().filter(o -> OrderStatus.PAID.equals(o.getStatus())).count();
    long shipped = orders.stream().filter(o -> OrderStatus.SHIPPED.equals(o.getStatus())).count();
    long completed = orders.stream().filter(o -> OrderStatus.COMPLETED.equals(o.getStatus())).count();
    long waitShip = orders.stream()
        .filter(o -> OrderStatus.PAID.equals(o.getStatus()))
        .count();
    BigDecimal revenue = BigDecimal.ZERO;
    long skuSold = 0;
    for (OrderItem item : shopItems) {
      Order o = orders.stream().filter(x -> x.getId().equals(item.getOrderId())).findFirst().orElse(null);
      if (o == null) {
        continue;
      }
      if (List.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.COMPLETED).contains(o.getStatus())) {
        revenue = revenue.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        skuSold += item.getQuantity();
      }
    }
    return new MerchantStatsDto(orders.size(), waitShip, paid + shipped + completed, completed, revenue, skuSold);
  }

  public List<OrderFulfillment> merchantFulfillments(Long shopId, Long orderId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    boolean mine = orderItems(orderId).stream().anyMatch(i -> shopId.equals(i.getShopId()));
    if (!mine) {
      throw new BusinessException(ErrorCodes.CONFLICT, "非本店订单");
    }
    return fulfillmentMapper.selectList(new LambdaQueryWrapper<OrderFulfillment>()
        .eq(OrderFulfillment::getOrderId, orderId).eq(OrderFulfillment::getShopId, shopId));
  }

  @Transactional
  public void processAfterSaleRefund(String orderNo, java.math.BigDecimal refundAmount, String refundType) {
    Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
    if (order == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    if (OrderStatus.REFUNDED.equals(order.getStatus())) {
      return;
    }
    String type = refundType != null ? refundType.toUpperCase() : "FULL";
    boolean full = "FULL".equals(type);
    java.math.BigDecimal target = refundAmount != null ? refundAmount : order.getPayAmount();
    if (target == null || target.signum() <= 0) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "退款金额无效");
    }
    // 部分退款允许超过商品原价/实付（运费补偿等），不再因金额>=实付强制改成全额
    List<PaymentRecord> paidList = paymentRecordMapper.selectList(new LambdaQueryWrapper<PaymentRecord>()
        .eq(PaymentRecord::getOrderNo, orderNo).orderByDesc(PaymentRecord::getId).last("LIMIT 1"));
    PaymentRecord paid = paidList.isEmpty() ? null : paidList.get(0);
    if (full) {
      for (OrderItem item : orderItems(order.getId())) {
        unwrap(inventoryClient.restock(new DeductStockRequest(item.getSkuId(), item.getQuantity())), "库存回滚失败");
      }
      refundPointsIfNeeded(order);
      int earned = order.getPayAmount() != null ? order.getPayAmount().intValue() : 0;
      if (earned > 0) {
        Map<String, Object> claw = new HashMap<>();
        claw.put("userId", order.getUserId());
        claw.put("delta", earned);
        claw.put("reason", "退款扣回赠送积分");
        claw.put("refNo", order.getOrderNo());
        try {
          unwrap(pointsClient.spend(claw), "积分扣回失败");
        } catch (BusinessException ignored) {
          // 积分不足时尽量扣减，不阻断退款
        }
      }
    }
    if (paid != null && "WALLET".equals(paid.getChannel())) {
      Map<String, Object> wr = new HashMap<>();
      wr.put("userId", order.getUserId());
      wr.put("amount", target);
      unwrap(walletClient.refund(wr), "余额退款失败");
    }
    String from = order.getStatus();
    order.setStatus(OrderStatus.REFUNDED);
    orderMapper.updateById(order);
    String overHint = (!full && order.getPayAmount() != null && target.compareTo(order.getPayAmount()) > 0)
        ? "（含超原价补偿）" : "";
    logStatus(order.getId(), from, OrderStatus.REFUNDED, "aftersale",
        (full ? "全额" : "部分") + "退款 " + target + overHint);
    notifyUser(order.getUserId(), "退款完成", "订单 " + orderNo + " 退款已处理");
  }

  public RobustnessStatsDto robustnessStats() {
    return new RobustnessStatsDto(
        countOutboxStatus("PENDING"),
        countOutboxStatus("DEAD"),
        payPostTaskService.countByStatus(PayPostTaskService.STATUS_PENDING),
        payPostTaskService.countByStatus(PayPostTaskService.STATUS_DEAD));
  }

  public int retryAllDeadOutbox() {
    List<OutboxMessage> dead = outboxMapper.selectList(new LambdaQueryWrapper<OutboxMessage>()
        .eq(OutboxMessage::getStatus, "DEAD")
        .orderByAsc(OutboxMessage::getId)
        .last("LIMIT 200"));
    for (OutboxMessage msg : dead) {
      resendOutbox(msg.getId());
    }
    return dead.size();
  }

  private long countOutboxStatus(String status) {
    Long c = outboxMapper.selectCount(new LambdaQueryWrapper<OutboxMessage>()
        .eq(OutboxMessage::getStatus, status));
    return c == null ? 0 : c;
  }

  public List<OutboxMessage> listDeadOutbox() {
    return outboxMapper.selectList(new LambdaQueryWrapper<OutboxMessage>()
        .in(OutboxMessage::getStatus, "PENDING", "DEAD")
        .orderByDesc(OutboxMessage::getId).last("LIMIT 100"));
  }

  public void resendOutbox(Long id) {
    OutboxMessage msg = outboxMapper.selectById(id);
    if (msg == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "消息不存在");
    }
    msg.setStatus("PENDING");
    msg.setRetryCount(0);
    msg.setLastError(null);
    outboxMapper.updateById(msg);
  }

  private void enqueueOrderPaid(String orderNo) {
    OutboxMessage msg = new OutboxMessage();
    msg.setTopic(MqTopics.ROUTING_ORDER_PAID);
    msg.setPayload(orderNo);
    msg.setStatus("PENDING");
    msg.setCreatedAt(LocalDateTime.now());
    msg.setRetryCount(0);
    outboxMapper.insert(msg);
  }

  private void enqueueOrderCompleted(Order order) {
    OutboxMessage msg = new OutboxMessage();
    msg.setTopic(MqTopics.ROUTING_ORDER_COMPLETED);
    msg.setPayload(order.getId() + ":" + order.getUserId() + ":" + order.getOrderNo());
    msg.setStatus("PENDING");
    msg.setCreatedAt(LocalDateTime.now());
    msg.setRetryCount(0);
    outboxMapper.insert(msg);
  }

  private void refundPointsIfNeeded(Order order) {
    if (order.getPointsUsed() == null || order.getPointsUsed() <= 0) {
      return;
    }
    Map<String, Object> body = new HashMap<>();
    body.put("userId", order.getUserId());
    body.put("delta", order.getPointsUsed());
    body.put("reason", "订单取消退还积分");
    body.put("refNo", order.getOrderNo());
    unwrap(pointsClient.earn(body), "积分退还失败");
  }

  private void notifyUser(Long userId, String title, String content) {
    try {
      Map<String, Object> body = new HashMap<>();
      body.put("userId", userId);
      body.put("title", title);
      body.put("content", content);
      identityClient.createNotification(body);
    } catch (Exception ignored) {
      // 通知失败不影响主流程
    }
  }

  private List<OrderFulfillment> fulfillments(Long orderId) {
    return fulfillmentMapper.selectList(
        new LambdaQueryWrapper<OrderFulfillment>().eq(OrderFulfillment::getOrderId, orderId));
  }

  /** 重复下单雷达：近 N 天同 SKU / 同商品其他规格 */
  public DuplicateCheckResult checkDuplicateOrders(Long userId, DuplicateCheckRequest request) {
    List<Long> skuIds = request != null && request.skuIds() != null
        ? request.skuIds().stream().filter(Objects::nonNull).distinct().toList()
        : List.of();
    if (skuIds.isEmpty()) {
      return new DuplicateCheckResult(false, DUPLICATE_LOOKBACK_DAYS, List.of(), "未勾选商品");
    }
    LocalDateTime since = LocalDateTime.now().minusDays(DUPLICATE_LOOKBACK_DAYS);
    Map<Long, Long> skuToProduct = new HashMap<>();
    Set<Long> productIds = new HashSet<>();
    for (Long skuId : skuIds) {
      try {
        RemoteSku sku = unwrap(productClient.getSku(skuId), "商品服务不可用");
        skuToProduct.put(skuId, sku.getProductId());
        if (sku.getProductId() != null) {
          productIds.add(sku.getProductId());
        }
      } catch (RuntimeException ignored) {
        // 单个 SKU 解析失败不影响整体
      }
    }
    List<Order> recent = orderMapper.selectList(new LambdaQueryWrapper<Order>()
        .eq(Order::getUserId, userId)
        .in(Order::getStatus, List.of(
            OrderStatus.CREATED, OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.COMPLETED))
        .ge(Order::getCreatedAt, since)
        .orderByDesc(Order::getId)
        .last("LIMIT 40"));
    if (recent.isEmpty()) {
      return new DuplicateCheckResult(false, DUPLICATE_LOOKBACK_DAYS, List.of(), "近两周无相似购买");
    }
    Map<Long, Order> orderMap = recent.stream()
        .collect(Collectors.toMap(Order::getId, o -> o, (a, b) -> a, LinkedHashMap::new));
    List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
        .in(OrderItem::getOrderId, orderMap.keySet()));
    List<DuplicateHitDto> hits = new ArrayList<>();
    Set<String> dedupe = new HashSet<>();
    for (OrderItem item : items) {
      Order order = orderMap.get(item.getOrderId());
      if (order == null || item.getSkuId() == null) {
        continue;
      }
      String matchType = null;
      String suggestion = null;
      if (skuIds.contains(item.getSkuId())) {
        matchType = "SAME_SKU";
        suggestion = OrderStatus.CREATED.equals(order.getStatus())
            ? "你有一笔未支付的相同规格订单，可去支付或取消后再下"
            : "近两周已买过同规格，可考虑追加数量或转赠，避免重复囤货";
      } else {
        Long productId = null;
        try {
          RemoteSku past = unwrap(productClient.getSku(item.getSkuId()), "商品服务不可用");
          productId = past.getProductId();
        } catch (RuntimeException ignored) {
          // skip soft match
        }
        if (productId != null && productIds.contains(productId)) {
          matchType = "SAME_PRODUCT";
          suggestion = "近两周买过同款其他规格，确认是否仍需再买";
        }
      }
      if (matchType == null) {
        continue;
      }
      String key = order.getId() + ":" + item.getSkuId() + ":" + matchType;
      if (!dedupe.add(key)) {
        continue;
      }
      LocalDateTime orderedAt = order.getPaidAt() != null ? order.getPaidAt() : order.getCreatedAt();
      hits.add(new DuplicateHitDto(
          order.getId(),
          order.getOrderNo(),
          order.getStatus(),
          item.getSkuId(),
          item.getProductName(),
          item.getSkuName(),
          item.getQuantity(),
          item.getPrice(),
          orderedAt,
          matchType,
          suggestion));
    }
    hits.sort(Comparator.comparing(DuplicateHitDto::orderedAt, Comparator.nullsLast(Comparator.reverseOrder())));
    boolean has = !hits.isEmpty();
    String summary = has
        ? ("发现 " + hits.size() + " 条近 " + DUPLICATE_LOOKBACK_DAYS + " 天相似订单，请确认是否重复下单")
        : "近两周无相似购买";
    return new DuplicateCheckResult(has, DUPLICATE_LOOKBACK_DAYS, hits, summary);
  }

  /** 到货冲突日历：对照在途/待发订单的预计送达日 */
  public DeliveryConflictResult checkDeliveryConflicts(Long userId, DeliveryConflictRequest request) {
    boolean flex = request != null
        && request.deliveryPreference() != null
        && "FLEX".equalsIgnoreCase(request.deliveryPreference().trim());
    LocalDate preferred = null;
    if (request != null && request.preferredDeliveryDate() != null && !request.preferredDeliveryDate().isBlank()) {
      preferred = parsePreferredDate(request.preferredDeliveryDate());
    }
    LocalDate thisEta = preferred != null
        ? preferred
        : LocalDate.now().plusDays(flex ? ETA_FLEX_DAYS : ETA_NORMAL_DAYS);

    LocalDate windowEnd = LocalDate.now().plusDays(14);
    List<Order> open = orderMapper.selectList(new LambdaQueryWrapper<Order>()
        .eq(Order::getUserId, userId)
        .in(Order::getStatus, List.of(OrderStatus.CREATED, OrderStatus.PAID, OrderStatus.SHIPPED))
        .orderByDesc(Order::getId)
        .last("LIMIT 30"));
    List<DeliverySlotDto> upcoming = new ArrayList<>();
    for (Order order : open) {
      LocalDate eta = resolveEta(order);
      if (eta == null || eta.isBefore(LocalDate.now()) || eta.isAfter(windowEnd)) {
        continue;
      }
      upcoming.add(new DeliverySlotDto(
          order.getId(),
          order.getOrderNo(),
          order.getStatus(),
          eta,
          order.getDeliveryPreference() != null ? order.getDeliveryPreference() : "NORMAL",
          order.getPreferredDeliveryDate() != null));
    }
    upcoming.sort(Comparator.comparing(DeliverySlotDto::estimatedDate));
    long conflictCount = upcoming.stream().filter(s -> thisEta.equals(s.estimatedDate())).count();
    boolean conflict = conflictCount > 0;
    List<LocalDate> suggested = new ArrayList<>();
    Set<LocalDate> busy = upcoming.stream().map(DeliverySlotDto::estimatedDate).collect(Collectors.toSet());
    LocalDate cursor = LocalDate.now().plusDays(1);
    while (suggested.size() < 3 && !cursor.isAfter(LocalDate.now().plusDays(14))) {
      if (!busy.contains(cursor) && !cursor.equals(thisEta)) {
        suggested.add(cursor);
      }
      cursor = cursor.plusDays(1);
    }
    String summary;
    if (conflict) {
      summary = "预计 " + thisEta + " 还有 " + conflictCount + " 笔订单送达，建议改日达或合并签收";
    } else {
      summary = "预计送达 " + thisEta + "，与近期订单无冲突";
    }
    return new DeliveryConflictResult(thisEta, conflict, (int) conflictCount, upcoming, suggested, summary);
  }

  private LocalDate resolveEta(Order order) {
    if (order.getPreferredDeliveryDate() != null) {
      return order.getPreferredDeliveryDate();
    }
    LocalDateTime base = order.getPaidAt() != null ? order.getPaidAt() : order.getCreatedAt();
    if (base == null) {
      return null;
    }
    boolean flex = order.getDeliveryPreference() != null
        && "FLEX".equalsIgnoreCase(order.getDeliveryPreference());
    return base.toLocalDate().plusDays(flex ? ETA_FLEX_DAYS : ETA_NORMAL_DAYS);
  }

  /** 规格后悔锁：查询可换规格（支付后短窗口 + 未发货） */
  public SpecSwapInfoDto specSwapInfo(Long userId, Long orderId, Long itemId) {
    Order order = requireUserOrder(userId, orderId);
    OrderItem item = requireOrderItem(orderId, itemId);
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime deadline = order.getPaidAt() != null
        ? order.getPaidAt().plusMinutes(SPEC_SWAP_WINDOW_MINUTES)
        : null;
    String blockReason = specSwapBlockReason(order, item, now, deadline);
    List<SpecSwapOptionDto> options = List.of();
    if (blockReason == null) {
      options = buildSpecOptions(item);
      boolean anyEligible = options.stream().anyMatch(SpecSwapOptionDto::eligible);
      if (!anyEligible) {
        blockReason = "暂无同价或更低规格可免费换（更高容量/溢价款不支持免费换）";
      }
    }
    Long remaining = null;
    if (deadline != null && now.isBefore(deadline) && OrderStatus.PAID.equals(order.getStatus())) {
      remaining = ChronoUnit.SECONDS.between(now, deadline);
    }
    boolean canSwap = blockReason == null;
    return new SpecSwapInfoDto(
        canSwap,
        canSwap ? "短窗口内可换同款规格：同价免费，更高价补差价，更低价退差价（余额结算）" : blockReason,
        SPEC_SWAP_WINDOW_MINUTES,
        deadline,
        remaining,
        options);
  }

  @Transactional
  public OrderDetailDto swapOrderItemSpec(Long userId, Long orderId, Long itemId, SwapSpecRequest request) {
    if (request == null || request.newSkuId() == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请选择新规格");
    }
    Order order = requireUserOrder(userId, orderId);
    OrderItem item = requireOrderItem(orderId, itemId);
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime deadline = order.getPaidAt() != null
        ? order.getPaidAt().plusMinutes(SPEC_SWAP_WINDOW_MINUTES)
        : null;
    String blockReason = specSwapBlockReason(order, item, now, deadline);
    if (blockReason != null) {
      throw new BusinessException(ErrorCodes.CONFLICT, blockReason);
    }
    if (Objects.equals(item.getSkuId(), request.newSkuId())) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "已是该规格");
    }
    RemoteSku oldSku = unwrap(productClient.getSku(item.getSkuId()), "原规格不可用");
    RemoteSku newSku = unwrap(productClient.getSku(request.newSkuId()), "新规格不可用");
    if (oldSku.getProductId() == null || !oldSku.getProductId().equals(newSku.getProductId())) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "只能换同款商品的其他规格");
    }
    if (newSku.getPrice() == null || item.getPrice() == null) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "规格价格异常");
    }
    RemoteStock stock = unwrap(inventoryClient.getStock(newSku.getId()), "库存服务不可用");
    if (stock.getAvailable() == null || stock.getAvailable() < item.getQuantity()) {
      throw new BusinessException(ErrorCodes.CONFLICT, "新规格库存不足");
    }
    BigDecimal oldLine = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
    BigDecimal newLine = newSku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
    BigDecimal delta = newLine.subtract(oldLine).setScale(2, RoundingMode.HALF_UP);
    String settleRef = order.getOrderNo() + "-spec-" + itemId;
    if (delta.compareTo(BigDecimal.ZERO) > 0) {
      Map<String, Object> payBody = new HashMap<>();
      payBody.put("userId", userId);
      payBody.put("amount", delta);
      payBody.put("refNo", settleRef);
      unwrap(walletClient.pay(payBody), "补差价失败：请先充值余额");
    } else if (delta.compareTo(BigDecimal.ZERO) < 0) {
      Map<String, Object> refundBody = new HashMap<>();
      refundBody.put("userId", userId);
      refundBody.put("amount", delta.abs());
      refundBody.put("refNo", settleRef);
      unwrap(walletClient.refund(refundBody), "退差价失败，请稍后重试");
    }
    unwrap(inventoryClient.restock(new DeductStockRequest(item.getSkuId(), item.getQuantity())), "原规格库存回滚失败");
    try {
      unwrap(inventoryClient.deduct(new DeductStockRequest(newSku.getId(), item.getQuantity())), "新规格库存扣减失败");
    } catch (RuntimeException ex) {
      try {
        unwrap(inventoryClient.deduct(new DeductStockRequest(item.getSkuId(), item.getQuantity())), "库存恢复失败");
      } catch (RuntimeException ignored) {
        // best-effort restore
      }
      // 库存失败时尽量回滚差价
      try {
        if (delta.compareTo(BigDecimal.ZERO) > 0) {
          Map<String, Object> rollback = new HashMap<>();
          rollback.put("userId", userId);
          rollback.put("amount", delta);
          rollback.put("refNo", settleRef + "-rb");
          unwrap(walletClient.refund(rollback), "补差价回退失败");
        } else if (delta.compareTo(BigDecimal.ZERO) < 0) {
          Map<String, Object> rollback = new HashMap<>();
          rollback.put("userId", userId);
          rollback.put("amount", delta.abs());
          rollback.put("refNo", settleRef + "-rb");
          unwrap(walletClient.pay(rollback), "退差价回退失败");
        }
      } catch (RuntimeException ignored) {
        // best-effort
      }
      throw ex;
    }
    item.setSkuId(newSku.getId());
    item.setSkuName(newSku.getSkuName());
    item.setPrice(newSku.getPrice());
    item.setSpecSwapped(1);
    orderItemMapper.updateById(item);
    if (delta.compareTo(BigDecimal.ZERO) > 0) {
      order.setTotalAmount(safeAdd(order.getTotalAmount(), delta));
      order.setPayAmount(safeAdd(order.getPayAmount(), delta));
    } else if (delta.compareTo(BigDecimal.ZERO) < 0) {
      order.setTotalAmount(safeSub(order.getTotalAmount(), delta.abs()));
      order.setPayAmount(safeSub(order.getPayAmount(), delta.abs()));
    }
    orderMapper.updateById(order);
    String settleNote = delta.compareTo(BigDecimal.ZERO) > 0
        ? "补差价 ¥" + delta
        : (delta.compareTo(BigDecimal.ZERO) < 0 ? "退差价 ¥" + delta.abs() : "同价免费");
    logStatus(order.getId(), order.getStatus(), order.getStatus(), "buyer",
        "规格后悔锁：换为 " + newSku.getSkuName() + "（" + settleNote + "）");
    notifyUser(userId, "规格已更换",
        "订单 " + order.getOrderNo() + " 已换成「" + newSku.getSkuName() + "」，" + settleNote);
    return new OrderDetailDto(order, orderItems(orderId));
  }

  private String specSwapBlockReason(Order order, OrderItem item, LocalDateTime now, LocalDateTime deadline) {
    String st = order.getStatus();
    if (OrderStatus.CREATED.equals(st)) {
      return "请先完成支付后再换规格";
    }
    if (OrderStatus.SHIPPED.equals(st) || OrderStatus.COMPLETED.equals(st) || order.getShippedAt() != null) {
      return "订单已发货/完成，无法再换规格（后悔锁仅限未发货）";
    }
    if (!OrderStatus.PAID.equals(st)) {
      return "当前订单状态不可换规格（需已支付且未发货）";
    }
    List<OrderFulfillment> ffs = fulfillments(order.getId());
    boolean anyShipped = ffs.stream().anyMatch(f -> "SHIPPED".equalsIgnoreCase(f.getStatus()));
    if (anyShipped) {
      return "商家已发货，无法再换规格";
    }
    if (item.getSpecSwapped() != null && item.getSpecSwapped() == 1) {
      return "该商品已换过规格，短窗口内仅一次";
    }
    if (order.getPaidAt() == null || deadline == null) {
      return "支付时间异常，无法开启换规格";
    }
    if (!now.isBefore(deadline)) {
      return "换规格窗口已关闭（支付后 " + SPEC_SWAP_WINDOW_MINUTES + " 分钟内且未发货）";
    }
    return null;
  }

  private List<SpecSwapOptionDto> buildSpecOptions(OrderItem item) {
    RemoteSku current = unwrap(productClient.getSku(item.getSkuId()), "商品服务不可用");
    RemoteProductDetail product = unwrap(productClient.getProduct(current.getProductId()), "商品信息不可用");
    List<RemoteSku> skus = product.getSkus() != null ? product.getSkus() : List.of();
    List<SpecSwapOptionDto> options = new ArrayList<>();
    for (RemoteSku sku : skus) {
      if (sku.getId() == null) {
        continue;
      }
      int stock = 0;
      try {
        RemoteStock s = unwrap(inventoryClient.getStock(sku.getId()), "库存服务不可用");
        stock = s.getAvailable() != null ? s.getAvailable() : 0;
      } catch (RuntimeException ignored) {
        stock = 0;
      }
      boolean currentSku = Objects.equals(sku.getId(), item.getSkuId());
      String hint;
      boolean eligible;
      if (currentSku) {
        eligible = false;
        hint = "当前规格";
      } else if (sku.getPrice() == null || item.getPrice() == null) {
        eligible = false;
        hint = "价格异常";
      } else if (stock < item.getQuantity()) {
        eligible = false;
        hint = "库存不足";
      } else {
        eligible = true;
        BigDecimal lineDelta = sku.getPrice()
            .subtract(item.getPrice())
            .multiply(BigDecimal.valueOf(item.getQuantity()))
            .setScale(2, RoundingMode.HALF_UP);
        if (lineDelta.compareTo(BigDecimal.ZERO) > 0) {
          hint = "需补差价 ¥" + lineDelta + "（余额）";
        } else if (lineDelta.compareTo(BigDecimal.ZERO) < 0) {
          hint = "退差价 ¥" + lineDelta.abs() + "（余额）";
        } else {
          hint = "同价免费换";
        }
      }
      options.add(new SpecSwapOptionDto(
          sku.getId(), sku.getSkuName(), sku.getPrice(), stock, currentSku, eligible, hint));
    }
    return options;
  }

  private OrderItem requireOrderItem(Long orderId, Long itemId) {
    OrderItem item = orderItemMapper.selectById(itemId);
    if (item == null || !Objects.equals(item.getOrderId(), orderId)) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单商品不存在");
    }
    return item;
  }

  private static BigDecimal safeSub(BigDecimal base, BigDecimal diff) {
    if (base == null) {
      return BigDecimal.ZERO;
    }
    BigDecimal next = base.subtract(diff != null ? diff : BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    return next.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : next;
  }

  private static BigDecimal safeAdd(BigDecimal base, BigDecimal add) {
    BigDecimal left = base != null ? base : BigDecimal.ZERO;
    BigDecimal right = add != null ? add : BigDecimal.ZERO;
    return left.add(right).setScale(2, RoundingMode.HALF_UP);
  }

  public boolean hasPurchasedSkus(Long userId, List<Long> skuIds) {
    if (skuIds == null || skuIds.isEmpty()) {
      return false;
    }
    List<OrderItem> items = orderItemMapper.selectList(
        new LambdaQueryWrapper<OrderItem>().in(OrderItem::getSkuId, skuIds));
    if (items.isEmpty()) {
      return false;
    }
    Set<Long> orderIds = items.stream().map(OrderItem::getOrderId).collect(Collectors.toCollection(LinkedHashSet::new));
    Long count = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
        .in(Order::getId, orderIds)
        .eq(Order::getUserId, userId)
        .in(Order::getStatus, List.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.COMPLETED)));
    return count != null && count > 0;
  }

  /** 用户已购 SKU（画像推荐） */
  public List<OrderItem> listPurchasedItems(Long userId, int limit) {
    List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
        .eq(Order::getUserId, userId)
        .in(Order::getStatus, List.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.COMPLETED))
        .orderByDesc(Order::getId)
        .last("LIMIT 40"));
    if (orders.isEmpty()) {
      return List.of();
    }
    Set<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toCollection(LinkedHashSet::new));
    List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
        .in(OrderItem::getOrderId, orderIds)
        .orderByDesc(OrderItem::getId));
    int max = Math.max(1, limit);
    if (items.size() <= max) {
      return items;
    }
    return items.subList(0, max);
  }

  /** 已支付订单的购物篮（用于共现挖掘），每单返回 skuId 列表 */
  public List<List<Long>> listPaidOrderBaskets(int orderLimit) {
    List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
        .in(Order::getStatus, List.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.COMPLETED))
        .orderByDesc(Order::getId)
        .last("LIMIT " + Math.max(1, orderLimit)));
    List<List<Long>> baskets = new ArrayList<>();
    for (Order order : orders) {
      List<OrderItem> items = orderItems(order.getId());
      List<Long> skuIds = items.stream().map(OrderItem::getSkuId).filter(Objects::nonNull).distinct().toList();
      if (skuIds.size() >= 2) {
        baskets.add(skuIds);
      }
    }
    return baskets;
  }

  private void applyAddress(Order order, Long userId, Long addressId) {
    Long resolvedId = addressId;
    if (resolvedId == null) {
      List<RemoteAddress> addresses = unwrap(identityClient.listAddresses(userId), "收货地址不可用");
      if (addresses == null || addresses.isEmpty()) {
        throw new BusinessException(ErrorCodes.BAD_REQUEST, "请先添加收货地址");
      }
      RemoteAddress def = addresses.stream().filter(a -> a.getIsDefault() != null && a.getIsDefault() == 1)
          .findFirst().orElse(addresses.get(0));
      resolvedId = def.getId();
    }
    RemoteAddress address = unwrap(identityClient.getAddress(resolvedId, userId), "收货地址不可用");
    order.setReceiverName(address.getReceiverName());
    order.setReceiverPhone(address.getReceiverPhone());
    order.setReceiverAddress(address.fullAddress());
  }

  private void logStatus(Long orderId, String from, String to, String operator, String note) {
    OrderStatusLog log = new OrderStatusLog();
    log.setOrderId(orderId);
    log.setFromStatus(from);
    log.setToStatus(to);
    log.setOperator(operator);
    log.setNote(note);
    statusLogMapper.insert(log);
  }

  private Order requireUserOrder(Long userId, Long orderId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null || !order.getUserId().equals(userId)) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    return order;
  }

  public List<OrderItem> orderItems(Long orderId) {
    return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
  }

  private <T> T unwrap(ApiResponse<T> response, String fallback) {
    if (response == null) {
      throw new BusinessException(ErrorCodes.INTERNAL, fallback);
    }
    if (response.code() != 0) {
      throw new BusinessException(response.code(), response.message());
    }
    return response.data();
  }

  private static void requireIdempotentKey(String key, String action) {
    if (key == null || key.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, action + "须携带请求头 X-Idempotent-Key");
    }
  }

  private static void ensureCartQuantity(int quantity) {
    if (quantity <= 0 || quantity > MAX_CART_LINE_QTY) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "数量须为 1～" + MAX_CART_LINE_QTY);
    }
  }

  private void compensatingWalletRefund(Long userId, Order order, boolean walletPaid) {
    if (!walletPaid) {
      return;
    }
    Map<String, Object> wr = new HashMap<>();
    wr.put("userId", userId);
    wr.put("amount", order.getPayAmount());
    unwrap(walletClient.refund(wr), "支付失败，余额回退异常，请联系客服");
  }
}
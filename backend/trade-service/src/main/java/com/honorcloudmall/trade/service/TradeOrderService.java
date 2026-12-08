package com.honorcloudmall.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.constants.OrderStatus;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.mq.MqTopics;
import com.honorcloudmall.trade.client.IdentityClient;
import com.honorcloudmall.trade.client.InventoryClient;
import com.honorcloudmall.trade.client.ProductClient;
import com.honorcloudmall.trade.client.PointsClient;
import com.honorcloudmall.trade.client.ProductInternalClient;
import com.honorcloudmall.trade.client.PromotionClient;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteRequest;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteResponse;
import com.honorcloudmall.trade.client.dto.DeductStockRequest;
import com.honorcloudmall.trade.client.dto.RemoteAddress;
import com.honorcloudmall.trade.client.dto.RemoteProductDetail;
import com.honorcloudmall.trade.client.dto.RemoteSku;
import com.honorcloudmall.trade.client.dto.RemoteStock;
import com.honorcloudmall.trade.domain.CartItem;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.domain.OrderItem;
import com.honorcloudmall.trade.domain.OrderStatusLog;
import com.honorcloudmall.trade.dto.CartLineDto;
import com.honorcloudmall.trade.dto.CreateOrderRequest;
import com.honorcloudmall.trade.dto.OrderDetailDto;
import com.honorcloudmall.trade.dto.ShipOrderRequest;
import com.honorcloudmall.trade.dto.TradeStatsDto;
import com.honorcloudmall.trade.mapper.CartItemMapper;
import com.honorcloudmall.trade.mapper.OrderItemMapper;
import com.honorcloudmall.trade.mapper.OrderMapper;
import com.honorcloudmall.trade.mapper.OrderStatusLogMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TradeOrderService {
  private final CartItemMapper cartItemMapper;
  private final OrderMapper orderMapper;
  private final OrderItemMapper orderItemMapper;
  private final OrderStatusLogMapper statusLogMapper;
  private final ProductClient productClient;
  private final InventoryClient inventoryClient;
  private final PromotionClient promotionClient;
  private final IdentityClient identityClient;
  private final PointsClient pointsClient;
  private final ProductInternalClient productInternalClient;
  private final RabbitTemplate rabbitTemplate;

  public TradeOrderService(
      CartItemMapper cartItemMapper,
      OrderMapper orderMapper,
      OrderItemMapper orderItemMapper,
      OrderStatusLogMapper statusLogMapper,
      ProductClient productClient,
      InventoryClient inventoryClient,
      PromotionClient promotionClient,
      IdentityClient identityClient,
      PointsClient pointsClient,
      ProductInternalClient productInternalClient,
      RabbitTemplate rabbitTemplate) {
    this.cartItemMapper = cartItemMapper;
    this.orderMapper = orderMapper;
    this.orderItemMapper = orderItemMapper;
    this.statusLogMapper = statusLogMapper;
    this.productClient = productClient;
    this.inventoryClient = inventoryClient;
    this.promotionClient = promotionClient;
    this.identityClient = identityClient;
    this.pointsClient = pointsClient;
    this.productInternalClient = productInternalClient;
    this.rabbitTemplate = rabbitTemplate;
  }

  public void addCart(Long userId, Long skuId, int quantity) {
    CartItem existing = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
        .eq(CartItem::getUserId, userId).eq(CartItem::getSkuId, skuId));
    if (existing == null) {
      CartItem item = new CartItem();
      item.setUserId(userId);
      item.setSkuId(skuId);
      item.setQuantity(quantity);
      cartItemMapper.insert(item);
    } else {
      existing.setQuantity(existing.getQuantity() + quantity);
      cartItemMapper.updateById(existing);
    }
  }

  public void updateCart(Long userId, Long skuId, int quantity) {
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

  public List<CartItem> cart(Long userId) {
    return cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
  }

  public int cartCount(Long userId) {
    return cart(userId).stream().mapToInt(CartItem::getQuantity).sum();
  }

  public List<CartLineDto> cartDetails(Long userId) {
    List<CartLineDto> lines = new ArrayList<>();
    for (CartItem item : cart(userId)) {
      RemoteSku sku = unwrap(productClient.getSku(item.getSkuId()), "商品服务不可用");
      RemoteProductDetail product = unwrap(productClient.getProduct(sku.getProductId()), "商品信息不可用");
      lines.add(new CartLineDto(item.getSkuId(), item.getQuantity(), sku.getSkuName(), sku.getPrice(), product.getName()));
    }
    return lines;
  }

  @Transactional
  public OrderDetailDto createFromCart(Long userId, CreateOrderRequest request) {
    if (request == null) {
      request = new CreateOrderRequest(null, null, null);
    }
    List<CartItem> cart = cart(userId);
    if (cart.isEmpty()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "购物车为空");
    }
    BigDecimal total = BigDecimal.ZERO;
    List<OrderItem> pendingItems = new ArrayList<>();
    for (CartItem c : cart) {
      RemoteSku sku = unwrap(productClient.getSku(c.getSkuId()), "商品服务不可用");
      RemoteStock stock = unwrap(inventoryClient.getStock(c.getSkuId()), "库存服务不可用");
      if (stock.getAvailable() < c.getQuantity()) {
        throw new BusinessException(ErrorCodes.CONFLICT, "SKU " + c.getSkuId() + " 库存不足");
      }
      RemoteProductDetail product = unwrap(productClient.getProduct(sku.getProductId()), "商品信息不可用");
      BigDecimal line = sku.getPrice().multiply(BigDecimal.valueOf(c.getQuantity()));
      total = total.add(line);
      OrderItem item = new OrderItem();
      item.setSkuId(c.getSkuId());
      item.setProductName(product.getName());
      item.setSkuName(sku.getSkuName());
      item.setPrice(sku.getPrice());
      item.setQuantity(c.getQuantity());
      item.setShopId(product.getShopId());
      pendingItems.add(item);
    }

    BigDecimal discount = BigDecimal.ZERO;
    BigDecimal pay = total;
    String coupon = null;
    if (request.couponCode() != null && !request.couponCode().isBlank()) {
      ApplyCouponRemoteResponse applied = unwrap(promotionClient.apply(
          new ApplyCouponRemoteRequest(request.couponCode(), total)), "促销服务不可用");
      discount = applied.getDiscountAmount();
      pay = applied.getPayAmount();
      coupon = applied.getCode();
    }

    Order order = new Order();
    order.setOrderNo("O" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
    order.setUserId(userId);
    order.setTotalAmount(total);
    order.setDiscountAmount(discount);
    order.setPayAmount(pay);
    order.setCouponCode(coupon);
    order.setStatus(OrderStatus.CREATED);
    order.setRemark(request.remark());
    applyAddress(order, userId, request.addressId());
    orderMapper.insert(order);
    logStatus(order.getId(), null, OrderStatus.CREATED, "buyer", "创建订单");

    for (OrderItem item : pendingItems) {
      item.setOrderId(order.getId());
      orderItemMapper.insert(item);
    }
    cartItemMapper.delete(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
    return new OrderDetailDto(order, pendingItems);
  }

  @Transactional
  public Order pay(Long userId, Long orderId) {
    Order order = requireUserOrder(userId, orderId);
    if (!OrderStatus.CREATED.equals(order.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "订单状态不可支付");
    }
    List<OrderItem> items = orderItems(orderId);
    for (OrderItem item : items) {
      unwrap(inventoryClient.deduct(new DeductStockRequest(item.getSkuId(), item.getQuantity())), "库存扣减失败");
    }
    String from = order.getStatus();
    order.setStatus(OrderStatus.PAID);
    order.setPaidAt(LocalDateTime.now());
    orderMapper.updateById(order);
    logStatus(order.getId(), from, OrderStatus.PAID, "buyer", "支付成功");
    for (OrderItem item : items) {
      unwrap(productInternalClient.bumpSales(item.getSkuId(), item.getQuantity()), "销量更新失败");
    }
    int points = order.getPayAmount().intValue();
    if (points > 0) {
      Map<String, Object> body = new HashMap<>();
      body.put("userId", userId);
      body.put("delta", points);
      body.put("reason", "订单支付赠送积分");
      body.put("refNo", order.getOrderNo());
      unwrap(pointsClient.earn(body), "积分发放失败");
    }
    rabbitTemplate.convertAndSend(MqTopics.EXCHANGE_ORDER, MqTopics.ROUTING_ORDER_PAID, order.getOrderNo());
    return order;
  }

  @Transactional
  public Order cancel(Long userId, Long orderId) {
    Order order = requireUserOrder(userId, orderId);
    String from = order.getStatus();
    if (OrderStatus.CREATED.equals(order.getStatus())) {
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
    return order;
  }

  public List<Order> listOrders(Long userId, String status, String keyword) {
    LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<Order>()
        .eq(Order::getUserId, userId).orderByDesc(Order::getId);
    if (status != null && !status.isBlank()) {
      qw.eq(Order::getStatus, status);
    }
    if (keyword != null && !keyword.isBlank()) {
      qw.like(Order::getOrderNo, keyword);
    }
    return orderMapper.selectList(qw);
  }

  public OrderDetailDto detail(Long userId, Long orderId) {
    Order order = requireUserOrder(userId, orderId);
    return new OrderDetailDto(order, orderItems(orderId));
  }

  public List<OrderStatusLog> statusLogs(Long userId, Long orderId) {
    requireUserOrder(userId, orderId);
    return statusLogMapper.selectList(new LambdaQueryWrapper<OrderStatusLog>()
        .eq(OrderStatusLog::getOrderId, orderId).orderByAsc(OrderStatusLog::getId));
  }

  public List<Order> adminList(String status) {
    LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<Order>().orderByDesc(Order::getId);
    if (status != null && !status.isBlank()) {
      qw.eq(Order::getStatus, status);
    }
    return orderMapper.selectList(qw);
  }

  @Transactional
  public Order adminShip(Long orderId, ShipOrderRequest request) {
    Order order = orderMapper.selectById(orderId);
    if (order == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    if (!OrderStatus.PAID.equals(order.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "仅已支付订单可发货");
    }
    String from = order.getStatus();
    order.setStatus(OrderStatus.SHIPPED);
    order.setShippingCompany(request.shippingCompany());
    order.setTrackingNo(request.trackingNo());
    order.setShippedAt(LocalDateTime.now());
    orderMapper.updateById(order);
    logStatus(order.getId(), from, OrderStatus.SHIPPED, "admin", "商家发货");
    return order;
  }

  public List<Order> merchantOrders(Long shopId, String status) {
    List<OrderItem> shopItems = orderItemMapper.selectList(
        new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getShopId, shopId));
    Set<Long> orderIds = shopItems.stream().map(OrderItem::getOrderId).collect(Collectors.toCollection(LinkedHashSet::new));
    if (orderIds.isEmpty()) {
      return List.of();
    }
    LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<Order>().in(Order::getId, orderIds).orderByDesc(Order::getId);
    if (status != null && !status.isBlank()) {
      qw.eq(Order::getStatus, status);
    }
    return orderMapper.selectList(qw);
  }

  @Transactional
  public Order merchantShip(Long shopId, Long orderId, ShipOrderRequest request) {
    Order order = orderMapper.selectById(orderId);
    if (order == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    List<OrderItem> items = orderItems(orderId);
    for (OrderItem item : items) {
      if (item.getShopId() == null || !item.getShopId().equals(shopId)) {
        throw new BusinessException(ErrorCodes.CONFLICT, "订单含其他店铺商品，无法由本店发货");
      }
    }
    return adminShip(orderId, request);
  }

  public TradeStatsDto stats() {
    long total = orderMapper.selectCount(null);
    long paid = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, OrderStatus.PAID));
    long shipped = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, OrderStatus.SHIPPED));
    long completed = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, OrderStatus.COMPLETED));
    return new TradeStatsDto(total, paid, shipped, completed);
  }

  private void applyAddress(Order order, Long userId, Long addressId) {
    if (addressId == null) {
      return;
    }
    RemoteAddress address = unwrap(identityClient.getAddress(addressId, userId), "收货地址不可用");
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

  private List<OrderItem> orderItems(Long orderId) {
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
}
package com.honorcloudmall.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.mq.MqTopics;
import com.honorcloudmall.trade.client.InventoryClient;
import com.honorcloudmall.trade.client.ProductClient;
import com.honorcloudmall.trade.client.PromotionClient;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteRequest;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteResponse;
import com.honorcloudmall.trade.client.dto.DeductStockRequest;
import com.honorcloudmall.trade.client.dto.RemoteSku;
import com.honorcloudmall.trade.client.dto.RemoteStock;
import com.honorcloudmall.trade.domain.CartItem;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.domain.OrderItem;
import com.honorcloudmall.trade.dto.CreateOrderRequest;
import com.honorcloudmall.trade.dto.OrderDetailDto;
import com.honorcloudmall.trade.mapper.CartItemMapper;
import com.honorcloudmall.trade.mapper.OrderItemMapper;
import com.honorcloudmall.trade.mapper.OrderMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TradeOrderService {
  private final CartItemMapper cartItemMapper;
  private final OrderMapper orderMapper;
  private final OrderItemMapper orderItemMapper;
  private final ProductClient productClient;
  private final InventoryClient inventoryClient;
  private final PromotionClient promotionClient;
  private final RabbitTemplate rabbitTemplate;

  public TradeOrderService(
      CartItemMapper cartItemMapper,
      OrderMapper orderMapper,
      OrderItemMapper orderItemMapper,
      ProductClient productClient,
      InventoryClient inventoryClient,
      PromotionClient promotionClient,
      RabbitTemplate rabbitTemplate) {
    this.cartItemMapper = cartItemMapper;
    this.orderMapper = orderMapper;
    this.orderItemMapper = orderItemMapper;
    this.productClient = productClient;
    this.inventoryClient = inventoryClient;
    this.promotionClient = promotionClient;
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

  public List<CartItem> cart(Long userId) {
    return cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
  }

  @Transactional
  public OrderDetailDto createFromCart(Long userId, CreateOrderRequest request) {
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
      BigDecimal line = sku.getPrice().multiply(BigDecimal.valueOf(c.getQuantity()));
      total = total.add(line);
      OrderItem item = new OrderItem();
      item.setSkuId(c.getSkuId());
      item.setProductName("商品#" + sku.getProductId());
      item.setSkuName(sku.getSkuName());
      item.setPrice(sku.getPrice());
      item.setQuantity(c.getQuantity());
      pendingItems.add(item);
    }

    BigDecimal discount = BigDecimal.ZERO;
    BigDecimal pay = total;
    String coupon = null;
    if (request.couponCode() != null && !request.couponCode().isBlank()) {
      ApiResponse<ApplyCouponRemoteResponse> promo = promotionClient.apply(
          new ApplyCouponRemoteRequest(request.couponCode(), total));
      ApplyCouponRemoteResponse applied = unwrap(promo, "促销服务不可用");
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
    order.setStatus("CREATED");
    orderMapper.insert(order);

    for (OrderItem item : pendingItems) {
      item.setOrderId(order.getId());
      orderItemMapper.insert(item);
    }
    cartItemMapper.delete(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
  return new OrderDetailDto(order, pendingItems);
  }

  @Transactional
  public Order pay(Long userId, Long orderId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null || !order.getUserId().equals(userId)) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    if (!"CREATED".equals(order.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "订单状态不可支付");
    }
    List<OrderItem> items = orderItemMapper.selectList(
        new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
    for (OrderItem item : items) {
      unwrap(inventoryClient.deduct(new DeductStockRequest(item.getSkuId(), item.getQuantity())), "库存扣减失败");
    }
    order.setStatus("PAID");
    order.setPaidAt(LocalDateTime.now());
    orderMapper.updateById(order);
    rabbitTemplate.convertAndSend(MqTopics.EXCHANGE_ORDER, MqTopics.ROUTING_ORDER_PAID, order.getOrderNo());
    return order;
  }

  public List<Order> listOrders(Long userId) {
    return orderMapper.selectList(new LambdaQueryWrapper<Order>()
        .eq(Order::getUserId, userId).orderByDesc(Order::getId));
  }

  public OrderDetailDto detail(Long userId, Long orderId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null || !order.getUserId().equals(userId)) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "订单不存在");
    }
    List<OrderItem> items = orderItemMapper.selectList(
        new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
    return new OrderDetailDto(order, items);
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
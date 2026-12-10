package com.honorcloudmall.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.trade.client.InventoryClient;
import com.honorcloudmall.trade.client.dto.DeductStockRequest;
import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.domain.TradeInOrder;
import com.honorcloudmall.trade.domain.TradeInQuote;
import com.honorcloudmall.trade.dto.TradeInQuoteRequest;
import com.honorcloudmall.trade.mapper.TradeInOrderMapper;
import com.honorcloudmall.trade.mapper.TradeInQuoteMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TradeInService {
  private static final Map<String, BigDecimal> BASE_PRICE = Map.of(
      "荣耀 magic 手机", new BigDecimal("2200"),
      "荣耀 magic", new BigDecimal("2200"),
      "荣耀平板", new BigDecimal("900"),
      "荣耀 buds 无线耳机", new BigDecimal("180"),
      "荣耀 buds", new BigDecimal("180"),
      "荣耀蓝牙键盘", new BigDecimal("120"),
      "magic", new BigDecimal("2200"),
      "平板", new BigDecimal("900"),
      "耳机", new BigDecimal("180"));

  private final TradeInQuoteMapper quoteMapper;
  private final TradeInOrderMapper tradeInOrderMapper;
  private final InventoryClient inventoryClient;

  @Value("${honor.trade-in.recycle-sku-id:101}")
  private long recycleSkuId;

  public TradeInService(
      TradeInQuoteMapper quoteMapper,
      TradeInOrderMapper tradeInOrderMapper,
      InventoryClient inventoryClient) {
    this.quoteMapper = quoteMapper;
    this.tradeInOrderMapper = tradeInOrderMapper;
    this.inventoryClient = inventoryClient;
  }

  public TradeInQuote createQuote(Long userId, TradeInQuoteRequest request) {
    BigDecimal base = estimateBase(request.deviceModel());
    BigDecimal conditionMul = switch (request.conditionGrade().toUpperCase(Locale.ROOT)) {
      case "S", "全新" -> new BigDecimal("1.00");
      case "A", "良好" -> new BigDecimal("0.85");
      case "B", "一般" -> new BigDecimal("0.70");
      case "C", "较差" -> new BigDecimal("0.55");
      default -> new BigDecimal("0.75");
    };
    boolean damaged = Boolean.TRUE.equals(request.hasDamage());
    BigDecimal damageMul = damaged ? new BigDecimal("0.82") : BigDecimal.ONE;
    BigDecimal amount = base.multiply(conditionMul).multiply(damageMul).setScale(2, RoundingMode.HALF_UP);
    TradeInQuote q = new TradeInQuote();
    q.setUserId(userId);
    q.setDeviceModel(request.deviceModel().trim());
    q.setConditionGrade(request.conditionGrade());
    q.setHasDamage(damaged ? 1 : 0);
    q.setQuoteAmount(amount.max(new BigDecimal("50")));
    q.setStatus("QUOTED");
    q.setExpireAt(LocalDateTime.now().plusHours(72));
    quoteMapper.insert(q);
    return q;
  }

  public List<TradeInQuote> listMine(Long userId) {
    return quoteMapper.selectList(new LambdaQueryWrapper<TradeInQuote>()
        .eq(TradeInQuote::getUserId, userId)
        .orderByDesc(TradeInQuote::getId)
        .last("LIMIT 20"));
  }

  public BigDecimal consumeForOrder(Long userId, Long quoteId, BigDecimal payableBeforeTradeIn) {
    if (quoteId == null) {
      return BigDecimal.ZERO;
    }
    TradeInQuote quote = quoteMapper.selectById(quoteId);
    if (quote == null || !userId.equals(quote.getUserId())) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "以旧换新估价单无效");
    }
    if (!"QUOTED".equals(quote.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "估价单已使用或失效");
    }
    if (quote.getExpireAt() != null && quote.getExpireAt().isBefore(LocalDateTime.now())) {
      quote.setStatus("EXPIRED");
      quoteMapper.updateById(quote);
      throw new BusinessException(ErrorCodes.CONFLICT, "估价单已过期，请重新估价");
    }
    BigDecimal deduct = quote.getQuoteAmount().min(payableBeforeTradeIn).max(BigDecimal.ZERO);
  // Mark consumed at order persist via bindQuoteToOrder
    return deduct;
  }

  @Transactional
  public void bindQuoteToOrder(Long userId, Long quoteId, Long orderId, BigDecimal deduct) {
    if (quoteId == null || deduct == null || deduct.signum() <= 0) {
      return;
    }
    TradeInQuote quote = quoteMapper.selectById(quoteId);
    if (quote == null || !userId.equals(quote.getUserId()) || !"QUOTED".equals(quote.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "以旧换新状态异常");
    }
    quote.setStatus("CONSUMED");
    quoteMapper.updateById(quote);
  }

  @Transactional
  public void fulfillOnOrderCompleted(Order order) {
    if (order.getTradeInQuoteId() == null
        || order.getTradeInDeduct() == null
        || order.getTradeInDeduct().signum() <= 0) {
      return;
    }
    Long exists = tradeInOrderMapper.selectCount(new LambdaQueryWrapper<TradeInOrder>()
        .eq(TradeInOrder::getOrderId, order.getId()));
    if (exists != null && exists > 0) {
      return;
    }
    TradeInOrder rec = new TradeInOrder();
    rec.setUserId(order.getUserId());
    rec.setQuoteId(order.getTradeInQuoteId());
    rec.setOrderId(order.getId());
    rec.setOrderNo(order.getOrderNo());
    rec.setRecycleSkuId(recycleSkuId);
    rec.setStatus("RECEIVED");
    tradeInOrderMapper.insert(rec);
    var body = new DeductStockRequest(recycleSkuId, 1);
    inventoryClient.restock(body);
  }

  private static BigDecimal estimateBase(String model) {
    String key = model == null ? "" : model.trim().toLowerCase(Locale.ROOT);
    for (Map.Entry<String, BigDecimal> e : BASE_PRICE.entrySet()) {
      if (key.contains(e.getKey())) {
        return e.getValue();
      }
    }
    return new BigDecimal("500");
  }
}
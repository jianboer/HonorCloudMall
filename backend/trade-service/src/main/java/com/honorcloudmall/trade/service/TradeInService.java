package com.honorcloudmall.trade.service;

import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.domain.TradeInQuote;
import com.honorcloudmall.trade.dto.TradeInQuoteRequest;
import java.math.BigDecimal;
import java.util.List;

public interface TradeInService {

  TradeInQuote createQuote(Long userId, TradeInQuoteRequest request);

  List<TradeInQuote> listMine(Long userId);

  BigDecimal consumeForOrder(Long userId, Long quoteId, BigDecimal payableBeforeTradeIn);

  void bindQuoteToOrder(Long userId, Long quoteId, Long orderId, BigDecimal deduct);

  void fulfillOnOrderCompleted(Order order);
}
package com.honorcloudmall.trade.dto;

import com.honorcloudmall.trade.domain.Order;
import com.honorcloudmall.trade.domain.OrderItem;
import java.util.List;

public record OrderDetailDto(Order order, List<OrderItem> items) {}
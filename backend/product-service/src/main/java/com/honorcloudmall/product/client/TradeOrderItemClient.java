package com.honorcloudmall.product.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.client.dto.RemoteOrderItem;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "trade-service", contextId = "productTradeOrderItems")
public interface TradeOrderItemClient {
  @GetMapping("/api/trade/internal/orders/{orderId}/items")
  ApiResponse<List<RemoteOrderItem>> orderItems(@PathVariable("orderId") Long orderId);
}
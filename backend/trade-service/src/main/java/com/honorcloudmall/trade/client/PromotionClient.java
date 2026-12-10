package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteRequest;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteResponse;
import com.honorcloudmall.trade.client.dto.FlashOrderContext;
import com.honorcloudmall.trade.client.dto.GroupBuyOrderContext;
import com.honorcloudmall.trade.client.dto.SeckillOrderContext;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "promotion-service", fallback = PromotionClientFallback.class)
public interface PromotionClient {
  @PostMapping("/api/promotions/coupons/internal/apply")
  ApiResponse<ApplyCouponRemoteResponse> apply(@RequestBody ApplyCouponRemoteRequest request);

  @PostMapping("/api/promotions/coupons/internal/mark-used")
  ApiResponse<Void> markCouponUsed(@RequestBody java.util.Map<String, Object> body);

  @PostMapping("/api/promotions/full-reduction/internal/apply")
  ApiResponse<java.math.BigDecimal> applyFullReduction(@RequestBody java.util.Map<String, Object> body);

  @PostMapping("/api/promotions/seckill/internal/consume")
  ApiResponse<SeckillOrderContext> consumeSeckill(@RequestBody Map<String, Object> body);

  @PostMapping("/api/promotions/seckill/internal/prepare")
  ApiResponse<SeckillOrderContext> prepareSeckill(@RequestBody Map<String, Object> body);

  @PostMapping("/api/promotions/seckill/internal/rollback")
  ApiResponse<Void> rollbackSeckill(@RequestBody Map<String, Object> body);

  @PostMapping("/api/promotions/group-buy/internal/consume")
  ApiResponse<GroupBuyOrderContext> consumeGroupBuy(@RequestBody Map<String, Object> body);

  @PostMapping("/api/promotions/flash/internal/consume")
  ApiResponse<FlashOrderContext> consumeFlash(@RequestBody Map<String, Object> body);

  @PostMapping("/api/promotions/flash/internal/prepare")
  ApiResponse<FlashOrderContext> prepareFlash(@RequestBody Map<String, Object> body);

  @PostMapping("/api/promotions/flash/internal/rollback")
  ApiResponse<Void> rollbackFlash(@RequestBody Map<String, Object> body);
}
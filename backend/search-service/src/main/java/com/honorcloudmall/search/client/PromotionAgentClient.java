package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.AgentCouponWire;
import com.honorcloudmall.search.client.dto.AgentFlashItemWire;
import com.honorcloudmall.search.client.dto.AgentSeckillWire;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(
    name = "promotion-service",
    contextId = "searchPromotionAgent",
    fallback = PromotionAgentClientFallback.class)
public interface PromotionAgentClient {
  @GetMapping("/api/promotions/flash/ongoing")
  ApiResponse<List<AgentFlashItemWire>> flashOngoing();

  @PostMapping("/api/promotions/flash/items/{itemId}/claim")
  ApiResponse<Void> claimFlash(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @PathVariable("itemId") Long itemId);

  @GetMapping("/api/promotions/seckill/ongoing")
  ApiResponse<List<AgentSeckillWire>> seckillOngoing();

  @PostMapping("/api/promotions/seckill/{id}/claim")
  ApiResponse<AgentSeckillWire> claimSeckill(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @PathVariable("id") Long activityId);

  @GetMapping("/api/promotions/coupons")
  ApiResponse<List<AgentCouponWire>> storeCoupons();

  @GetMapping("/api/promotions/coupons/mine")
  ApiResponse<List<AgentCouponWire>> myCoupons(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId);

  @PostMapping("/api/promotions/coupons/{code}/claim")
  ApiResponse<Void> claimCoupon(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_IDEMPOTENT_KEY) String idempotentKey,
      @PathVariable("code") String code);
}
package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteRequest;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "promotion-service")
public interface PromotionClient {
  @PostMapping("/api/promotions/coupons/apply")
  ApiResponse<ApplyCouponRemoteResponse> apply(@RequestBody ApplyCouponRemoteRequest request);
}
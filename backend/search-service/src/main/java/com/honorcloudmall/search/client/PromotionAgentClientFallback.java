package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.AgentCouponWire;
import com.honorcloudmall.search.client.dto.AgentFlashItemWire;
import com.honorcloudmall.search.client.dto.AgentSeckillWire;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PromotionAgentClientFallback implements PromotionAgentClient {
  @Override
  public ApiResponse<List<AgentFlashItemWire>> flashOngoing() {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "营销服务不可用");
  }

  @Override
  public ApiResponse<Void> claimFlash(Long userId, String idempotentKey, Long itemId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "营销服务不可用");
  }

  @Override
  public ApiResponse<List<AgentSeckillWire>> seckillOngoing() {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "营销服务不可用");
  }

  @Override
  public ApiResponse<AgentSeckillWire> claimSeckill(Long userId, String idempotentKey, Long activityId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "营销服务不可用");
  }

  @Override
  public ApiResponse<List<AgentCouponWire>> storeCoupons() {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "营销服务不可用");
  }

  @Override
  public ApiResponse<List<AgentCouponWire>> myCoupons(Long userId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "营销服务不可用");
  }

  @Override
  public ApiResponse<Void> claimCoupon(Long userId, String idempotentKey, String code) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "营销服务不可用");
  }
}
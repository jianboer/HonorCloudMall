package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteRequest;
import com.honorcloudmall.trade.client.dto.ApplyCouponRemoteResponse;
import com.honorcloudmall.trade.client.dto.FlashOrderContext;
import com.honorcloudmall.trade.client.dto.GroupBuyOrderContext;
import com.honorcloudmall.trade.client.dto.SeckillOrderContext;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class PromotionClientFallback implements PromotionClient {
  @Override
  public ApiResponse<ApplyCouponRemoteResponse> apply(ApplyCouponRemoteRequest request) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "营销服务暂不可用");
  }

  @Override
  public ApiResponse<Void> markCouponUsed(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "营销服务暂不可用，券核销将稍后重试");
  }

  @Override
  public ApiResponse<BigDecimal> applyFullReduction(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "营销服务暂不可用");
  }

  @Override
  public ApiResponse<SeckillOrderContext> consumeSeckill(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "秒杀服务暂不可用");
  }

  @Override
  public ApiResponse<SeckillOrderContext> prepareSeckill(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "秒杀服务暂不可用");
  }

  @Override
  public ApiResponse<Void> rollbackSeckill(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "秒杀服务暂不可用");
  }

  @Override
  public ApiResponse<GroupBuyOrderContext> consumeGroupBuy(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "拼团服务暂不可用");
  }

  @Override
  public ApiResponse<FlashOrderContext> consumeFlash(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "限时购服务暂不可用");
  }

  @Override
  public ApiResponse<FlashOrderContext> prepareFlash(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "限时购服务暂不可用");
  }

  @Override
  public ApiResponse<Void> rollbackFlash(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "限时购服务暂不可用");
  }
}
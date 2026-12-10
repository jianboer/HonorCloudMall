package com.honorcloudmall.aftersale.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class TradeOrderClientFallback implements TradeOrderClient {
  @Override
  public ApiResponse<TradeOrderClient.Eligibility> eligibility(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务暂不可用");
  }

  @Override
  public ApiResponse<TradeOrderClient.ConsultSnapshot> consultSnapshot(Long orderId, Long userId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务暂不可用");
  }
}
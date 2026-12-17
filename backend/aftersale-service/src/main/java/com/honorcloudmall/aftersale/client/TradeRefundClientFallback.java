package com.honorcloudmall.aftersale.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class TradeRefundClientFallback implements TradeRefundClient {
  @Override
  public ApiResponse<Void> refund(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务暂不可用，退款将稍后重试");
  }
}
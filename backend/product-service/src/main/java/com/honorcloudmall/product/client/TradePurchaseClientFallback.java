package com.honorcloudmall.product.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class TradePurchaseClientFallback implements TradePurchaseClient {
  @Override
  public ApiResponse<Boolean> purchasedCheck(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "交易服务暂不可用");
  }
}

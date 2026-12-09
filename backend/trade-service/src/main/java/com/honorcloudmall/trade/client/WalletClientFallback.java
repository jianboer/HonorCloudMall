package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class WalletClientFallback implements WalletClient {
  @Override
  public ApiResponse<Void> pay(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "钱包服务暂不可用");
  }

  @Override
  public ApiResponse<Void> refund(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "钱包服务暂不可用");
  }
}
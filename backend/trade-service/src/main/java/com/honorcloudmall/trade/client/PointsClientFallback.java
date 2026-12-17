package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class PointsClientFallback implements PointsClient {
  @Override
  public ApiResponse<Void> earn(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "积分服务暂不可用");
  }

  @Override
  public ApiResponse<Void> spend(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "积分服务暂不可用");
  }
}
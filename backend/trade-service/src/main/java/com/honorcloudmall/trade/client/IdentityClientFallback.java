package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.RemoteAddress;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class IdentityClientFallback implements IdentityClient {
  @Override
  public ApiResponse<List<RemoteAddress>> listAddresses(Long userId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "用户服务暂不可用");
  }

  @Override
  public ApiResponse<RemoteAddress> getAddress(Long id, Long userId) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "用户服务暂不可用");
  }

  @Override
  public ApiResponse<Void> createNotification(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "通知服务暂不可用");
  }
}
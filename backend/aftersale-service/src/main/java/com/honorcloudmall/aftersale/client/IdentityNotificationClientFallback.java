package com.honorcloudmall.aftersale.client;

import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class IdentityNotificationClientFallback implements IdentityNotificationClient {
  @Override
  public ApiResponse<Void> createNotification(Map<String, Object> body) {
    return ApiResponse.fail(ErrorCodes.INTERNAL, "通知服务暂不可用");
  }
}
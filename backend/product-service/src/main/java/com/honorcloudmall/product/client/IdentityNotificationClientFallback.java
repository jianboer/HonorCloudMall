package com.honorcloudmall.product.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class IdentityNotificationClientFallback implements IdentityNotificationClient {
  @Override
  public ApiResponse<Void> createNotification(Map<String, Object> body) {
    return ApiResponse.ok();
  }
}
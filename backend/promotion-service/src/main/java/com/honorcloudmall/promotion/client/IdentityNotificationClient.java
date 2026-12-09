package com.honorcloudmall.promotion.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
    name = "identity-service",
    contextId = "promotionIdentityNotification",
    fallback = IdentityNotificationClientFallback.class)
public interface IdentityNotificationClient {

  @PostMapping("/api/users/notifications/internal")
  ApiResponse<Void> createNotification(@RequestBody Map<String, Object> body);
}
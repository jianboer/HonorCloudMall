package com.honorcloudmall.product.client;

import com.honorcloudmall.common.core.result.ApiResponse;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "identity-service", contextId = "productIdentityNotification")
public interface IdentityNotificationClient {

  @PostMapping("/api/users/notifications/internal")
  ApiResponse<Void> createNotification(@RequestBody Map<String, Object> body);
}
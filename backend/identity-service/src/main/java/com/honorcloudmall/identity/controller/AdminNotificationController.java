package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.identity.service.NotificationService;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/admin/notifications")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class AdminNotificationController {
  private final NotificationService notificationService;

  public AdminNotificationController(NotificationService notificationService) {
    this.notificationService = notificationService;
  }

  @PostMapping("/broadcast")
  public ApiResponse<Integer> broadcast(@RequestBody Map<String, String> body) {
    int count = notificationService.broadcastAll(body.get("title"), body.get("content"));
    return ApiResponse.ok(count);
  }
}
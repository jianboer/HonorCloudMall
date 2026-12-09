package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.identity.service.AdminAuditService;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/internal")
public class InternalAdminAuditController {
  private final AdminAuditService adminAuditService;

  public InternalAdminAuditController(AdminAuditService adminAuditService) {
    this.adminAuditService = adminAuditService;
  }

  @PostMapping("/admin-audit")
  public ApiResponse<Void> record(@RequestBody Map<String, Object> body) {
    adminAuditService.record(body);
    return ApiResponse.ok();
  }
}
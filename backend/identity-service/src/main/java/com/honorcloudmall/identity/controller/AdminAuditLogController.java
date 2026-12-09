package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.identity.domain.AdminAuditLog;
import com.honorcloudmall.identity.service.AdminAuditService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/admin/audit-logs")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class AdminAuditLogController {
  private final AdminAuditService adminAuditService;

  public AdminAuditLogController(AdminAuditService adminAuditService) {
    this.adminAuditService = adminAuditService;
  }

  @GetMapping
  public ApiResponse<List<AdminAuditLog>> list(@RequestParam(defaultValue = "100") int limit) {
    return ApiResponse.ok(adminAuditService.listRecent(limit));
  }
}
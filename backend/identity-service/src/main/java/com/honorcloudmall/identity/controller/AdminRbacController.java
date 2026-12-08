package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.identity.domain.SysMenu;
import com.honorcloudmall.identity.domain.SysRole;
import com.honorcloudmall.identity.service.RbacService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/admin/rbac")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class AdminRbacController {
  private final RbacService rbacService;

  public AdminRbacController(RbacService rbacService) {
    this.rbacService = rbacService;
  }

  @GetMapping("/roles")
  public ApiResponse<List<SysRole>> roles() {
    return ApiResponse.ok(rbacService.roles());
  }

  @PostMapping("/roles")
  public ApiResponse<Long> createRole(@RequestParam String code, @RequestParam String name) {
    return ApiResponse.ok(rbacService.saveRole(code, name));
  }

  @GetMapping("/menus")
  public ApiResponse<List<SysMenu>> menus(@RequestParam(required = false) String scope) {
    return ApiResponse.ok(rbacService.menus(scope));
  }

  @PostMapping("/menus")
  public ApiResponse<Long> createMenu(@RequestBody SysMenu menu) {
    return ApiResponse.ok(rbacService.saveMenu(menu));
  }

  @GetMapping("/role-menus")
  public ApiResponse<List<Long>> roleMenus(@RequestParam Long roleId) {
    return ApiResponse.ok(rbacService.roleMenuIds(roleId));
  }

  @PostMapping("/role-menus")
  public ApiResponse<Void> assignRoleMenus(@RequestBody Map<String, Object> body) {
    Long roleId = Long.valueOf(body.get("roleId").toString());
    @SuppressWarnings("unchecked")
    List<Integer> raw = (List<Integer>) body.get("menuIds");
    List<Long> menuIds = raw != null ? raw.stream().map(Integer::longValue).toList() : List.of();
    rbacService.assignMenus(roleId, menuIds);
    return ApiResponse.ok();
  }
}
package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.identity.domain.User;
import com.honorcloudmall.identity.service.UserService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/admin")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class AdminUserController {
  private final UserService userService;

  public AdminUserController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping("/list")
  public ApiResponse<List<User>> list() {
    return ApiResponse.ok(userService.listAll());
  }

  @PostMapping("/{userId}/status")
  public ApiResponse<Void> setStatus(@PathVariable Long userId, @RequestParam int status) {
    userService.setStatus(userId, status);
    return ApiResponse.ok();
  }
}
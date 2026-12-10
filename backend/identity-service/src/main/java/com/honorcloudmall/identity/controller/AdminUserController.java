package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.identity.domain.User;
import com.honorcloudmall.identity.dto.AdminUserCreateRequest;
import com.honorcloudmall.identity.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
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

  /** 创建买家或商家账号（开店前须先有 MERCHANT 账号，再在店铺管理绑定店主） */
  @PostMapping
  public ApiResponse<Long> create(@Valid @RequestBody AdminUserCreateRequest request) {
    return ApiResponse.ok(userService.createByAdmin(request));
  }

  @PostMapping("/{userId}/status")
  public ApiResponse<Void> setStatus(@PathVariable Long userId, @RequestParam int status) {
    userService.setStatus(userId, status);
    return ApiResponse.ok();
  }
}
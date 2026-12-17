package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.identity.domain.SysMenu;
import com.honorcloudmall.identity.dto.PasswordChangeRequest;
import com.honorcloudmall.identity.dto.ProfileUpdateRequest;
import com.honorcloudmall.identity.dto.UserProfileResponse;
import com.honorcloudmall.identity.service.RbacService;
import com.honorcloudmall.identity.service.UserService;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
  private final UserService userService;
  private final RbacService rbacService;

  public UserController(UserService userService, RbacService rbacService) {
    this.userService = userService;
    this.rbacService = rbacService;
  }

  @GetMapping("/me")
  public ApiResponse<UserProfileResponse> me(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(userService.profile(userId));
  }

  /** 当前用户可见菜单（管理端 PLATFORM / 商家 MERCHANT） */
  @GetMapping("/me/menus")
  public ApiResponse<List<SysMenu>> myMenus(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam String scope) {
    return ApiResponse.ok(rbacService.menusForUser(userId, scope));
  }

  @PutMapping("/me")
  public ApiResponse<Void> updateProfile(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody ProfileUpdateRequest request) {
    userService.updateProfile(userId, request);
    return ApiResponse.ok();
  }

  @PutMapping("/me/password")
  public ApiResponse<Void> changePassword(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody PasswordChangeRequest request) {
    userService.changePassword(userId, request);
    return ApiResponse.ok();
  }
}
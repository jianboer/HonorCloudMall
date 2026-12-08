package com.honorcloudmall.identity.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.identity.domain.UserFavorite;
import com.honorcloudmall.identity.service.FavoriteService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/favorites")
public class FavoriteController {
  private final FavoriteService favoriteService;

  public FavoriteController(FavoriteService favoriteService) {
    this.favoriteService = favoriteService;
  }

  @GetMapping
  public ApiResponse<List<UserFavorite>> list(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(favoriteService.list(userId));
  }

  @PostMapping("/{productId}")
  public ApiResponse<Void> add(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long productId) {
    favoriteService.add(userId, productId);
    return ApiResponse.ok();
  }

  @DeleteMapping("/{productId}")
  public ApiResponse<Void> remove(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long productId) {
    favoriteService.remove(userId, productId);
    return ApiResponse.ok();
  }
}
package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.domain.Shop;
import com.honorcloudmall.product.service.ShopFollowService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shops")
public class ShopSocialController {
  private final ShopFollowService shopFollowService;

  public ShopSocialController(ShopFollowService shopFollowService) {
    this.shopFollowService = shopFollowService;
  }

  @PostMapping("/{shopId}/follow")
  public ApiResponse<Void> follow(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long shopId) {
    shopFollowService.follow(userId, shopId);
    return ApiResponse.ok();
  }

  @DeleteMapping("/{shopId}/follow")
  public ApiResponse<Void> unfollow(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long shopId) {
    shopFollowService.unfollow(userId, shopId);
    return ApiResponse.ok();
  }

  @GetMapping("/followed")
  public ApiResponse<List<Shop>> followed(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(shopFollowService.listShops(userId));
  }
}
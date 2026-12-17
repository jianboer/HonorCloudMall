package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.product.domain.Banner;
import com.honorcloudmall.product.dto.BannerSaveRequest;
import com.honorcloudmall.product.service.BannerService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/banners")
public class BannerController {
  private final BannerService bannerService;

  public BannerController(BannerService bannerService) {
    this.bannerService = bannerService;
  }

  @GetMapping
  public ApiResponse<List<Banner>> list(@RequestParam(required = false) Long shopId) {
    return ApiResponse.ok(bannerService.activeList(shopId));
  }

  @PostMapping("/admin/save")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Long> save(@Valid @RequestBody BannerSaveRequest request) {
    return ApiResponse.ok(bannerService.save(request, 0L));
  }
}
package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.domain.Product;
import com.honorcloudmall.product.dto.HesitationProductDto;
import com.honorcloudmall.product.service.FootprintService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/footprints")
public class FootprintController {
  private final FootprintService footprintService;

  public FootprintController(FootprintService footprintService) {
    this.footprintService = footprintService;
  }

  @GetMapping
  public ApiResponse<List<Product>> list(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(footprintService.recentProducts(userId));
  }

  @GetMapping("/hesitation")
  public ApiResponse<List<HesitationProductDto>> hesitation(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam(defaultValue = "6") int limit) {
    return ApiResponse.ok(footprintService.hesitationProducts(userId, limit));
  }
}
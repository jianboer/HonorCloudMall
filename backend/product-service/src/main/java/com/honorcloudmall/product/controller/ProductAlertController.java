package com.honorcloudmall.product.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.product.dto.ProductAlertDto;
import com.honorcloudmall.product.dto.ProductAlertSubscribeRequest;
import com.honorcloudmall.product.service.ProductAlertService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/alerts")
public class ProductAlertController {
  private final ProductAlertService alertService;

  public ProductAlertController(ProductAlertService alertService) {
    this.alertService = alertService;
  }

  @GetMapping("/mine")
  public ApiResponse<List<ProductAlertDto>> mine(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(alertService.listMine(userId));
  }

  @PostMapping("/{productId}")
  public ApiResponse<Void> subscribe(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long productId,
      @Valid @RequestBody ProductAlertSubscribeRequest request) {
    alertService.subscribe(userId, productId, request.alertType(), request.targetPrice());
    return ApiResponse.ok();
  }

  @DeleteMapping("/{productId}/{alertType}")
  public ApiResponse<Void> unsubscribe(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long productId,
      @PathVariable String alertType) {
    alertService.unsubscribe(userId, productId, alertType);
    return ApiResponse.ok();
  }
}
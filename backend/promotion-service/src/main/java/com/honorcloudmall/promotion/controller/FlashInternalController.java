package com.honorcloudmall.promotion.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.promotion.dto.FlashConsumeRequest;
import com.honorcloudmall.promotion.dto.FlashOrderContext;
import com.honorcloudmall.promotion.service.FlashPromotionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/flash/internal")
public class FlashInternalController {
  private final FlashPromotionService flashPromotionService;

  public FlashInternalController(FlashPromotionService flashPromotionService) {
    this.flashPromotionService = flashPromotionService;
  }

  @PostMapping("/consume")
  public ApiResponse<FlashOrderContext> consume(@Valid @RequestBody FlashConsumeRequest request) {
    return ApiResponse.ok(flashPromotionService.consumeClaim(request.userId(), request.flashItemId()));
  }
}
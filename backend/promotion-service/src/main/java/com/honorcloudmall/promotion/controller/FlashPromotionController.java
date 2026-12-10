package com.honorcloudmall.promotion.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.promotion.dto.FlashItemViewDto;
import com.honorcloudmall.promotion.dto.FlashPromotionSaveRequest;
import com.honorcloudmall.promotion.service.FlashPromotionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/flash")
public class FlashPromotionController {
  private final FlashPromotionService flashPromotionService;

  public FlashPromotionController(FlashPromotionService flashPromotionService) {
    this.flashPromotionService = flashPromotionService;
  }

  @GetMapping("/ongoing")
  public ApiResponse<List<FlashItemViewDto>> ongoing() {
    return ApiResponse.ok(flashPromotionService.ongoingItems());
  }

  @PostMapping("/admin/save")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Long> save(@Valid @RequestBody FlashPromotionSaveRequest request) {
    return ApiResponse.ok(flashPromotionService.save(request));
  }
}
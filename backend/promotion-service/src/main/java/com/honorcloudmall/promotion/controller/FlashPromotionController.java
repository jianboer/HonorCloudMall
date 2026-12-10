package com.honorcloudmall.promotion.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.promotion.dto.FlashItemViewDto;
import com.honorcloudmall.promotion.dto.FlashPromotionSaveRequest;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.redis.IdempotentService;
import com.honorcloudmall.promotion.service.FlashPromotionService;
import jakarta.validation.Valid;
import java.time.Duration;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/flash")
public class FlashPromotionController {
  private final FlashPromotionService flashPromotionService;
  private final IdempotentService idempotentService;

  public FlashPromotionController(
      FlashPromotionService flashPromotionService, IdempotentService idempotentService) {
    this.flashPromotionService = flashPromotionService;
    this.idempotentService = idempotentService;
  }

  @GetMapping("/ongoing")
  public ApiResponse<List<FlashItemViewDto>> ongoing() {
    return ApiResponse.ok(flashPromotionService.ongoingItems());
  }

  @PostMapping("/items/{itemId}/claim")
  public ApiResponse<Void> claim(
      @RequestHeader(value = ServiceConstants.HEADER_USER_ID, required = false) Long userId,
      @RequestHeader(value = ServiceConstants.HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @PathVariable Long itemId) {
    String scope = "flash:claim:" + itemId + ":" + (userId != null ? userId : "guest");
    if (!idempotentService.accept(scope, idempotentKey, Duration.ofMinutes(10))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "请勿重复抢购");
    }
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "请先登录再抢购");
    }
    flashPromotionService.claimSlot(userId, itemId);
    return ApiResponse.ok();
  }

  @PostMapping("/admin/save")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Long> save(@Valid @RequestBody FlashPromotionSaveRequest request) {
    return ApiResponse.ok(flashPromotionService.save(request));
  }
}
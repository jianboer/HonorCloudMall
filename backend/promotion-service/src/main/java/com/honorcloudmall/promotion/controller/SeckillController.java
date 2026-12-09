package com.honorcloudmall.promotion.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.promotion.domain.SeckillActivity;
import com.honorcloudmall.promotion.dto.SeckillSaveRequest;
import com.honorcloudmall.promotion.service.SeckillService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import com.honorcloudmall.common.redis.IdempotentService;
import static com.honorcloudmall.common.core.constants.ServiceConstants.HEADER_IDEMPOTENT_KEY;
import java.time.Duration;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/seckill")
public class SeckillController {
  private final SeckillService seckillService;
  private final IdempotentService idempotentService;

  public SeckillController(SeckillService seckillService, IdempotentService idempotentService) {
    this.seckillService = seckillService;
    this.idempotentService = idempotentService;
  }

  @GetMapping("/ongoing")
  public ApiResponse<List<SeckillActivity>> ongoing() {
    return ApiResponse.ok(seckillService.ongoing());
  }

  @PostMapping("/admin/save")
  @RequireRole(ServiceConstants.ROLE_ADMIN)
  public ApiResponse<Long> save(@Valid @RequestBody SeckillSaveRequest request) {
    return ApiResponse.ok(seckillService.save(request));
  }

  @PostMapping("/{id}/claim")
  public ApiResponse<SeckillActivity> claim(
      @RequestHeader(value = ServiceConstants.HEADER_USER_ID, required = false) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @PathVariable Long id) {
    String scope = "seckill:" + id + ":" + (userId != null ? userId : "guest");
    if (!idempotentService.accept(scope, idempotentKey, Duration.ofMinutes(10))) {
      throw new BusinessException(ErrorCodes.CONFLICT, "请勿重复抢购");
    }
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "请先登录再抢购");
    }
    return ApiResponse.ok(seckillService.claimSlot(userId, id));
  }
}
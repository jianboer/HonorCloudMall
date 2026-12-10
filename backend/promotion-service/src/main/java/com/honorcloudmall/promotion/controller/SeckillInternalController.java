package com.honorcloudmall.promotion.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.promotion.dto.SeckillConsumeRequest;
import com.honorcloudmall.promotion.dto.SeckillOrderContext;
import com.honorcloudmall.promotion.service.SeckillService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/seckill/internal")
public class SeckillInternalController {
  private final SeckillService seckillService;

  public SeckillInternalController(SeckillService seckillService) {
    this.seckillService = seckillService;
  }

  /** 核销抢购资格并返回秒杀价信息（trade-service 创建订单时调用） */
  @PostMapping("/consume")
  public ApiResponse<SeckillOrderContext> consume(@Valid @RequestBody SeckillConsumeRequest request) {
    return ApiResponse.ok(seckillService.consumeClaim(request.userId(), request.activityId()));
  }

  @PostMapping("/prepare")
  public ApiResponse<SeckillOrderContext> prepare(@Valid @RequestBody SeckillConsumeRequest request) {
    return ApiResponse.ok(seckillService.previewClaim(request.userId(), request.activityId()));
  }

  @PostMapping("/rollback")
  public ApiResponse<Void> rollback(@Valid @RequestBody SeckillConsumeRequest request) {
    seckillService.rollbackConsume(request.userId(), request.activityId());
    return ApiResponse.ok();
  }
}
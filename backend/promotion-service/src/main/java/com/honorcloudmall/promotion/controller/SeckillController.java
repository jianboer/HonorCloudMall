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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/seckill")
public class SeckillController {
  private final SeckillService seckillService;

  public SeckillController(SeckillService seckillService) {
    this.seckillService = seckillService;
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
  public ApiResponse<SeckillActivity> claim(@PathVariable Long id) {
    return ApiResponse.ok(seckillService.claimSlot(id));
  }
}
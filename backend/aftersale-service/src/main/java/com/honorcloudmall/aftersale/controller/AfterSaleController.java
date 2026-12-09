package com.honorcloudmall.aftersale.controller;

import static com.honorcloudmall.common.core.constants.ServiceConstants.HEADER_IDEMPOTENT_KEY;
import com.honorcloudmall.aftersale.dto.AfterSaleTimelineItem;
import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.aftersale.domain.AfterSaleRequest;
import com.honorcloudmall.aftersale.dto.CreateAfterSaleRequest;
import com.honorcloudmall.aftersale.service.AfterSaleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aftersale")
public class AfterSaleController {
  private final AfterSaleService afterSaleService;

  public AfterSaleController(AfterSaleService afterSaleService) {
    this.afterSaleService = afterSaleService;
  }

  @PostMapping("/requests")
  public ApiResponse<Long> create(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(value = HEADER_IDEMPOTENT_KEY, required = false) String idempotentKey,
      @Valid @RequestBody CreateAfterSaleRequest request) {
    return ApiResponse.ok(afterSaleService.create(userId, request, idempotentKey));
  }

  @GetMapping("/requests/{id}/timeline")
  public ApiResponse<List<AfterSaleTimelineItem>> timeline(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long id) {
    return ApiResponse.ok(afterSaleService.timeline(userId, id));
  }

  @GetMapping("/requests")
  public ApiResponse<List<AfterSaleRequest>> list(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(afterSaleService.listByUser(userId));
  }

  @PostMapping("/admin/{id}/approve")
  public ApiResponse<Void> approve(@PathVariable Long id, @RequestParam boolean pass) {
    afterSaleService.approve(id, pass);
    return ApiResponse.ok();
  }
}
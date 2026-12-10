package com.honorcloudmall.aftersale.controller;

import com.honorcloudmall.aftersale.dto.OrderConsultDetailDto;
import com.honorcloudmall.aftersale.dto.OrderConsultThreadDto;
import com.honorcloudmall.aftersale.dto.PostConsultMessageRequest;
import com.honorcloudmall.aftersale.service.OrderConsultService;
import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.common.web.RequireRole;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aftersale/admin/consults")
@RequireRole(ServiceConstants.ROLE_ADMIN)
public class AdminOrderConsultController {
  private final OrderConsultService consultService;

  public AdminOrderConsultController(OrderConsultService consultService) {
    this.consultService = consultService;
  }

  @GetMapping
  public ApiResponse<PageResult<OrderConsultThreadDto>> list(
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ApiResponse.ok(consultService.adminList(status, page, size));
  }

  @GetMapping("/{threadId}")
  public ApiResponse<OrderConsultDetailDto> detail(@PathVariable Long threadId) {
    return ApiResponse.ok(consultService.adminDetail(threadId));
  }

  @PostMapping("/{threadId}/messages")
  public ApiResponse<OrderConsultDetailDto> reply(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long adminId,
      @PathVariable Long threadId,
      @Valid @RequestBody PostConsultMessageRequest request) {
    return ApiResponse.ok(consultService.adminReply(adminId, threadId, request.content()));
  }

  @PostMapping("/{threadId}/status")
  public ApiResponse<Void> status(@PathVariable Long threadId, @RequestBody Map<String, String> body) {
    consultService.adminStatus(threadId, body.get("status"));
    return ApiResponse.ok();
  }
}
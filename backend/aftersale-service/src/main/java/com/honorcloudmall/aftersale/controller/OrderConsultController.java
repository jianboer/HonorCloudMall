package com.honorcloudmall.aftersale.controller;

import com.honorcloudmall.aftersale.domain.OrderConsultThread;
import com.honorcloudmall.aftersale.dto.OpenOrderConsultRequest;
import com.honorcloudmall.aftersale.dto.OrderConsultDetailDto;
import com.honorcloudmall.aftersale.dto.OrderConsultThreadDto;
import com.honorcloudmall.aftersale.dto.PostConsultMessageRequest;
import com.honorcloudmall.aftersale.service.OrderConsultService;
import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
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
@RequestMapping("/api/aftersale/consults")
@RequireRole(ServiceConstants.ROLE_BUYER)
public class OrderConsultController {
  private final OrderConsultService consultService;

  public OrderConsultController(OrderConsultService consultService) {
    this.consultService = consultService;
  }

  @PostMapping
  public ApiResponse<OrderConsultDetailDto> open(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody OpenOrderConsultRequest request) {
    return ApiResponse.ok(consultService.open(userId, request));
  }

  @GetMapping("/mine")
  public ApiResponse<List<OrderConsultThreadDto>> mine(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(consultService.listMine(userId));
  }

  @GetMapping("/by-order")
  public ApiResponse<Long> threadIdByOrder(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam Long orderId) {
    OrderConsultThread t = consultService.findByOrder(userId, orderId);
    return ApiResponse.ok(t != null ? t.getId() : null);
  }

  @GetMapping("/{threadId}")
  public ApiResponse<OrderConsultDetailDto> detail(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long threadId) {
    return ApiResponse.ok(consultService.detailForUser(userId, threadId));
  }

  @PostMapping("/{threadId}/messages")
  public ApiResponse<OrderConsultDetailDto> message(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @PathVariable Long threadId,
      @Valid @RequestBody PostConsultMessageRequest request) {
    return ApiResponse.ok(consultService.buyerMessage(userId, threadId, request.content()));
  }
}
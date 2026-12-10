package com.honorcloudmall.search.controller;

import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.dto.ShoppingAssistantRequest;
import com.honorcloudmall.search.dto.ShoppingAssistantResponse;
import com.honorcloudmall.search.service.ShoppingAssistantService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search/assistant")
public class ShoppingAssistantController {
  private final ShoppingAssistantService assistantService;

  public ShoppingAssistantController(ShoppingAssistantService assistantService) {
    this.assistantService = assistantService;
  }

  @PostMapping("/ask")
  public ApiResponse<ShoppingAssistantResponse> ask(@Valid @RequestBody ShoppingAssistantRequest request) {
    return ApiResponse.ok(assistantService.ask(request.query()));
  }
}
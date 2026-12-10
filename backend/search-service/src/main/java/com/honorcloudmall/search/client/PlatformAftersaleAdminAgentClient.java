package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentAfterSaleWire;
import java.math.BigDecimal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "aftersale-service",
    contextId = "searchPlatformAftersaleAdminAgent",
    fallback = PlatformAftersaleAdminAgentClientFallback.class)
public interface PlatformAftersaleAdminAgentClient {
  @GetMapping("/api/aftersale/admin/requests")
  ApiResponse<PageResult<AgentAfterSaleWire>> requests(
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size);

  @PostMapping("/api/aftersale/admin/{id}/approve")
  ApiResponse<Void> approve(
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @PathVariable("id") Long id,
      @RequestParam boolean pass);

  @PostMapping("/api/aftersale/admin/{id}/refund")
  ApiResponse<Void> refund(
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @PathVariable("id") Long id,
      @RequestParam(required = false) BigDecimal amount);
}
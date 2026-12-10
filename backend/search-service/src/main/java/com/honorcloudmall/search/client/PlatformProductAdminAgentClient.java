package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentProductWire;
import com.honorcloudmall.search.client.dto.AgentShopWire;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "product-service",
    contextId = "searchPlatformProductAdminAgent",
    fallback = PlatformProductAdminAgentClientFallback.class)
public interface PlatformProductAdminAgentClient {
  @GetMapping("/api/products/admin/platform/shops")
  ApiResponse<List<AgentShopWire>> shops(@RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role);

  @GetMapping("/api/products/admin/platform/products/pending")
  ApiResponse<PageResult<AgentProductWire>> pendingProducts(
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size);

  @PostMapping("/api/products/admin/platform/products/audit")
  ApiResponse<Void> auditProduct(
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam Long productId,
      @RequestParam boolean pass);

  @PostMapping("/api/products/admin/platform/shops/audit")
  ApiResponse<Void> auditShop(
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam Long shopId,
      @RequestParam int status);
}
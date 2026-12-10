package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.client.dto.AgentProductWire;
import com.honorcloudmall.search.client.dto.AgentReviewWire;
import com.honorcloudmall.search.client.dto.AgentShopWire;
import java.util.List;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "product-service",
    contextId = "searchMerchantCatalogAgent",
    fallback = MerchantCatalogAgentClientFallback.class)
public interface MerchantCatalogAgentClient {
  @GetMapping("/api/merchant/shops")
  ApiResponse<List<AgentShopWire>> shops(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role);

  @GetMapping("/api/merchant/products")
  ApiResponse<PageResult<AgentProductWire>> products(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(required = false) Long shopId,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int size);

  @GetMapping("/api/merchant/banners")
  ApiResponse<List<Map<String, Object>>> banners(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(required = false) Long shopId);

  @GetMapping("/api/merchant/reviews")
  ApiResponse<List<AgentReviewWire>> reviews(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(required = false) Long shopId);

  @PostMapping("/api/merchant/reviews/{reviewId}/reply")
  ApiResponse<Void> replyReview(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @RequestParam(required = false) Long shopId,
      @PathVariable("reviewId") Long reviewId,
      @RequestBody Map<String, String> body);
}
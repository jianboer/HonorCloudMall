package com.honorcloudmall.trade.client;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.trade.client.dto.RemoteAddress;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "identity-service")
public interface IdentityClient {
  @GetMapping("/api/users/addresses/{id}")
  ApiResponse<RemoteAddress> getAddress(
      @PathVariable("id") Long id,
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId);
}
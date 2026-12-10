package com.honorcloudmall.search.client;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.search.client.dto.AgentAddressWire;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "identity-service", contextId = "searchIdentityAgent", fallback = IdentityAgentClientFallback.class)
public interface IdentityAgentClient {
  @GetMapping("/api/users/addresses")
  ApiResponse<List<AgentAddressWire>> listAddresses(@RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId);
}
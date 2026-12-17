package com.honorcloudmall.search.service.agent.platform;

import com.honorcloudmall.search.dto.AgentToolPermissionDto;
import com.honorcloudmall.search.dto.AgentToolPermissionSaveRequest;
import java.util.List;
import java.util.Set;

public interface PlatformAgentToolPermissionService {

  List<AgentToolPermissionDto> listForUser(Long userId);

  Set<String> enabledToolNames(Long userId);

  void assertAllowed(Long userId, String toolName);

  List<AgentToolPermissionDto> save(Long userId, AgentToolPermissionSaveRequest request);
}

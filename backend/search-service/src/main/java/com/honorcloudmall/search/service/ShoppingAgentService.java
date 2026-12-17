package com.honorcloudmall.search.service;

import com.honorcloudmall.search.dto.AgentConversationMessage;
import com.honorcloudmall.search.dto.AgentRunResponse;
import com.honorcloudmall.search.dto.AgentSkillTemplateDto;
import com.honorcloudmall.search.dto.AgentToolPermissionDto;
import com.honorcloudmall.search.dto.AgentToolPermissionSaveRequest;
import com.honorcloudmall.search.dto.ShoppingAgentChatResponse;
import com.honorcloudmall.search.dto.ShoppingAgentProfileDto;
import com.honorcloudmall.search.dto.ShoppingAgentSkillDto;
import com.honorcloudmall.search.dto.ShoppingAgentSkillSaveRequest;
import java.util.List;
import java.util.Map;

public interface ShoppingAgentService {

  List<AgentSkillTemplateDto> templates();

  List<Map<String, Object>> listTools();

  List<AgentToolPermissionDto> getToolPermissions(Long userId);

  List<AgentToolPermissionDto> saveToolPermissions(Long userId, AgentToolPermissionSaveRequest request);

  AgentRunResponse runAgent(Long userId, String query);

  AgentRunResponse runAgent(Long userId, String query, List<AgentConversationMessage> history);

  ShoppingAgentChatResponse chat(Long userId, String query);

  ShoppingAgentChatResponse chat(Long userId, String query, List<AgentConversationMessage> history);

  ShoppingAgentProfileDto getProfile(Long userId);

  ShoppingAgentProfileDto saveProfile(Long userId, ShoppingAgentProfileDto body);

  List<ShoppingAgentSkillDto> listSkills(Long userId);

  ShoppingAgentSkillDto saveSkill(Long userId, ShoppingAgentSkillSaveRequest request);

  void deleteSkill(Long userId, Long skillId);

  ShoppingAgentSkillDto learnFromLastQuery(Long userId, String query, Map<String, Object> parsedFilters);
}
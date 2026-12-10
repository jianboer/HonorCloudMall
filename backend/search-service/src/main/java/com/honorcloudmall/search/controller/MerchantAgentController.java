package com.honorcloudmall.search.controller;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.web.RequireRole;
import com.honorcloudmall.search.dto.AgentRunResponse;
import com.honorcloudmall.search.dto.AgentSkillTemplateDto;
import com.honorcloudmall.search.dto.AgentToolPermissionDto;
import com.honorcloudmall.search.dto.AgentToolPermissionSaveRequest;
import com.honorcloudmall.search.dto.RoleAgentRunRequest;
import com.honorcloudmall.search.dto.ShoppingAgentProfileDto;
import com.honorcloudmall.search.dto.ShoppingAgentSkillDto;
import com.honorcloudmall.search.dto.ShoppingAgentSkillSaveRequest;
import com.honorcloudmall.search.service.MerchantAgentService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search/agent/merchant")
@RequireRole({ServiceConstants.ROLE_MERCHANT, ServiceConstants.ROLE_ADMIN})
public class MerchantAgentController {
  private final MerchantAgentService agentService;

  public MerchantAgentController(MerchantAgentService agentService) {
    this.agentService = agentService;
  }

  @GetMapping("/templates")
  public ApiResponse<List<AgentSkillTemplateDto>> templates() {
    return ApiResponse.ok(agentService.templates());
  }

  @GetMapping("/tools")
  public ApiResponse<List<Map<String, Object>>> tools() {
    return ApiResponse.ok(agentService.listTools());
  }

  @GetMapping("/permissions")
  public ApiResponse<List<AgentToolPermissionDto>> permissions(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(agentService.getToolPermissions(userId));
  }

  @PostMapping("/permissions")
  public ApiResponse<List<AgentToolPermissionDto>> savePermissions(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody AgentToolPermissionSaveRequest request) {
    return ApiResponse.ok(agentService.saveToolPermissions(userId, request));
  }

  @PostMapping("/run")
  public ApiResponse<AgentRunResponse> run(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestHeader(ServiceConstants.HEADER_USER_ROLE) String role,
      @Valid @RequestBody RoleAgentRunRequest request) {
    return ApiResponse.ok(agentService.runAgent(userId, role, request.shopId(), request.query(), request.history()));
  }

  @GetMapping("/profile")
  public ApiResponse<ShoppingAgentProfileDto> profile(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(agentService.getProfile(userId));
  }

  @PostMapping("/profile")
  public ApiResponse<ShoppingAgentProfileDto> saveProfile(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestBody ShoppingAgentProfileDto body) {
    return ApiResponse.ok(agentService.saveProfile(userId, body));
  }

  @GetMapping("/skills")
  public ApiResponse<List<ShoppingAgentSkillDto>> skills(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId) {
    return ApiResponse.ok(agentService.listSkills(userId));
  }

  @PostMapping("/skills")
  public ApiResponse<ShoppingAgentSkillDto> saveSkill(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @Valid @RequestBody ShoppingAgentSkillSaveRequest request) {
    return ApiResponse.ok(agentService.saveSkill(userId, request));
  }

  @DeleteMapping("/skills")
  public ApiResponse<Void> deleteSkill(
      @RequestHeader(ServiceConstants.HEADER_USER_ID) Long userId,
      @RequestParam Long id) {
    agentService.deleteSkill(userId, id);
    return ApiResponse.ok();
  }
}
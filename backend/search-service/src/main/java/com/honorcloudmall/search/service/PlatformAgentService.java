package com.honorcloudmall.search.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.search.domain.PlatformAgentProfile;
import com.honorcloudmall.search.domain.PlatformAgentSkill;
import com.honorcloudmall.search.dto.AgentConversationMessage;
import com.honorcloudmall.search.dto.AgentRunResponse;
import com.honorcloudmall.search.dto.AgentSkillTemplateDto;
import com.honorcloudmall.search.dto.AgentToolPermissionDto;
import com.honorcloudmall.search.dto.AgentToolPermissionSaveRequest;
import com.honorcloudmall.search.dto.ShoppingAgentProfileDto;
import com.honorcloudmall.search.dto.ShoppingAgentSkillDto;
import com.honorcloudmall.search.dto.ShoppingAgentSkillSaveRequest;
import com.honorcloudmall.search.mapper.PlatformAgentProfileMapper;
import com.honorcloudmall.search.mapper.PlatformAgentSkillMapper;
import com.honorcloudmall.search.service.agent.AgentExecutionContext;
import com.honorcloudmall.search.service.agent.AgentSystemPrompts;
import com.honorcloudmall.search.service.agent.OpenAiAgentOrchestrator;
import com.honorcloudmall.search.service.agent.platform.PlatformAgentToolExecutor;
import com.honorcloudmall.search.service.agent.platform.PlatformAgentToolPermissionService;
import com.honorcloudmall.search.service.agent.platform.PlatformAgentToolSchemas;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformAgentService {
  private static final List<AgentSkillTemplateDto> TEMPLATES = List.of(
      new AgentSkillTemplateDto("AUDIT_STRICT", "审核从严", "商品/店铺审核倾向谨慎", Map.of()),
      new AgentSkillTemplateDto("AFTERSALE_SLA", "售后时效", "优先处理待审批售后", Map.of()),
      new AgentSkillTemplateDto("OPS_HEALTH", "运维巡检", "关注死信与补偿任务", Map.of()),
      new AgentSkillTemplateDto("ORDER_FOCUS", "订单大盘", "先看全站订单统计", Map.of()),
      new AgentSkillTemplateDto("CUSTOM", "自定义", "运营备注", Map.of("note", "")));

  private final PlatformAgentProfileMapper profileMapper;
  private final PlatformAgentSkillMapper skillMapper;
  private final OpenAiAgentOrchestrator orchestrator;
  private final PlatformAgentToolSchemas toolSchemas;
  private final PlatformAgentToolExecutor toolExecutor;
  private final PlatformAgentToolPermissionService permissionService;
  private final ObjectMapper objectMapper = new ObjectMapper();

  public PlatformAgentService(
      PlatformAgentProfileMapper profileMapper,
      PlatformAgentSkillMapper skillMapper,
      OpenAiAgentOrchestrator orchestrator,
      PlatformAgentToolSchemas toolSchemas,
      PlatformAgentToolExecutor toolExecutor,
      PlatformAgentToolPermissionService permissionService) {
    this.profileMapper = profileMapper;
    this.skillMapper = skillMapper;
    this.orchestrator = orchestrator;
    this.toolSchemas = toolSchemas;
    this.toolExecutor = toolExecutor;
    this.permissionService = permissionService;
  }

  public List<AgentSkillTemplateDto> templates() {
    return TEMPLATES;
  }

  public List<Map<String, Object>> listTools() {
    return toolSchemas.toolCatalog();
  }

  public List<AgentToolPermissionDto> getToolPermissions(Long userId) {
    return permissionService.listForUser(userId);
  }

  public List<AgentToolPermissionDto> saveToolPermissions(Long userId, AgentToolPermissionSaveRequest request) {
    return permissionService.save(userId, request);
  }

  public AgentRunResponse runAgent(Long userId, String role, String query) {
    return runAgent(userId, role, query, List.of());
  }

  public AgentRunResponse runAgent(
      Long userId, String role, String query, List<AgentConversationMessage> history) {
    requireUser(userId);
    if (query == null || query.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请输入指令");
    }
    PlatformAgentProfile profile = loadOrCreateProfile(userId);
    String skillCtx = buildSkillContext(listEnabledSkills(userId), profile.getFocusSummary());
    String name = profile.getAgentName() != null ? profile.getAgentName() : "平台运营助手";
    Set<String> allowed = permissionService.enabledToolNames(userId);
    String prompt = AgentSystemPrompts.platformAgent(name, skillCtx, allowed);
    String effectiveRole = role != null ? role : ServiceConstants.ROLE_ADMIN;
    try {
      AgentExecutionContext.set(new AgentExecutionContext.State(userId, effectiveRole, null));
      return orchestrator.runDelegated(
          userId, query.trim(), name, allowed, prompt, toolSchemas, toolExecutor::execute, history);
    } finally {
      AgentExecutionContext.clear();
    }
  }

  public ShoppingAgentProfileDto getProfile(Long userId) {
    requireUser(userId);
    PlatformAgentProfile p = loadOrCreateProfile(userId);
    return new ShoppingAgentProfileDto(p.getAgentName(), p.getFocusSummary());
  }

  @Transactional
  public ShoppingAgentProfileDto saveProfile(Long userId, ShoppingAgentProfileDto body) {
    requireUser(userId);
    PlatformAgentProfile p = loadOrCreateProfile(userId);
    if (body.agentName() != null && !body.agentName().isBlank()) {
      p.setAgentName(body.agentName().trim());
    }
    if (body.focusSummary() != null) {
      p.setFocusSummary(body.focusSummary().trim());
    }
    profileMapper.updateById(p);
    return new ShoppingAgentProfileDto(p.getAgentName(), p.getFocusSummary());
  }

  public List<ShoppingAgentSkillDto> listSkills(Long userId) {
    requireUser(userId);
    return skillMapper.selectList(new LambdaQueryWrapper<PlatformAgentSkill>()
        .eq(PlatformAgentSkill::getUserId, userId)
        .orderByAsc(PlatformAgentSkill::getSortOrder)).stream().map(this::toDto).toList();
  }

  @Transactional
  public ShoppingAgentSkillDto saveSkill(Long userId, ShoppingAgentSkillSaveRequest request) {
    requireUser(userId);
    loadOrCreateProfile(userId);
    PlatformAgentSkill row = skillMapper.selectOne(new LambdaQueryWrapper<PlatformAgentSkill>()
        .eq(PlatformAgentSkill::getUserId, userId)
        .eq(PlatformAgentSkill::getSkillCode, request.skillCode()));
    if (row == null) {
      row = new PlatformAgentSkill();
      row.setUserId(userId);
      row.setSkillCode(request.skillCode());
    }
    row.setTitle(request.title());
    row.setConfigJson(writeConfig(request.config()));
    row.setEnabled(request.enabled() == null || request.enabled() ? 1 : 0);
    row.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 0);
    if (row.getId() == null) {
      skillMapper.insert(row);
    } else {
      skillMapper.updateById(row);
    }
    return toDto(row);
  }

  @Transactional
  public void deleteSkill(Long userId, Long skillId) {
    skillMapper.delete(new LambdaQueryWrapper<PlatformAgentSkill>()
        .eq(PlatformAgentSkill::getId, skillId)
        .eq(PlatformAgentSkill::getUserId, userId));
  }

  private PlatformAgentProfile loadOrCreateProfile(Long userId) {
    PlatformAgentProfile p = profileMapper.selectById(userId);
    if (p != null) {
      return p;
    }
    p = new PlatformAgentProfile();
    p.setUserId(userId);
    p.setAgentName("平台运营助手");
    p.setFocusSummary("");
    profileMapper.insert(p);
    return p;
  }

  private List<PlatformAgentSkill> listEnabledSkills(Long userId) {
    return skillMapper.selectList(new LambdaQueryWrapper<PlatformAgentSkill>()
        .eq(PlatformAgentSkill::getUserId, userId)
        .eq(PlatformAgentSkill::getEnabled, 1)
        .orderByAsc(PlatformAgentSkill::getSortOrder));
  }

  private String buildSkillContext(List<PlatformAgentSkill> skills, String focus) {
    StringBuilder sb = new StringBuilder();
    if (focus != null && !focus.isBlank()) {
      sb.append("运营侧重：").append(focus.trim()).append("\n");
    }
    for (PlatformAgentSkill skill : skills) {
      Map<String, Object> cfg = readConfig(skill.getConfigJson());
      String note = cfg.get("note") instanceof String s ? s : null;
      if (note != null && !note.isBlank()) {
        sb.append("- ").append(skill.getTitle()).append("：").append(note).append("\n");
        continue;
      }
      switch (skill.getSkillCode()) {
        case "AUDIT_STRICT" -> sb.append("- 审核商品/店铺时从严把关。\n");
        case "AFTERSALE_SLA" -> sb.append("- 优先处理待审批售后单。\n");
        case "OPS_HEALTH" -> sb.append("- 关注 Outbox/支付补偿死信。\n");
        case "ORDER_FOCUS" -> sb.append("- 先看全站订单大盘。\n");
        default -> { }
      }
    }
    return sb.toString();
  }

  private ShoppingAgentSkillDto toDto(PlatformAgentSkill row) {
    return new ShoppingAgentSkillDto(
        row.getId(),
        row.getSkillCode(),
        row.getTitle(),
        readConfig(row.getConfigJson()),
        row.getEnabled() == null || row.getEnabled() == 1,
        row.getSortOrder() != null ? row.getSortOrder() : 0);
  }

  private Map<String, Object> readConfig(String json) {
    if (json == null || json.isBlank()) {
      return Map.of();
    }
    try {
      return objectMapper.readValue(json, new TypeReference<>() {});
    } catch (Exception ex) {
      return Map.of();
    }
  }

  private String writeConfig(Map<String, Object> config) {
    try {
      return config == null || config.isEmpty() ? "{}" : objectMapper.writeValueAsString(config);
    } catch (Exception ex) {
      return "{}";
    }
  }

  private static void requireUser(Long userId) {
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "请先登录");
    }
  }
}
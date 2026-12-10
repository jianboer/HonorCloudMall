package com.honorcloudmall.search.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.search.domain.MerchantAgentProfile;
import com.honorcloudmall.search.domain.MerchantAgentSkill;
import com.honorcloudmall.search.dto.AgentConversationMessage;
import com.honorcloudmall.search.dto.AgentRunResponse;
import com.honorcloudmall.search.dto.AgentSkillTemplateDto;
import com.honorcloudmall.search.dto.AgentToolPermissionDto;
import com.honorcloudmall.search.dto.AgentToolPermissionSaveRequest;
import com.honorcloudmall.search.dto.ShoppingAgentProfileDto;
import com.honorcloudmall.search.dto.ShoppingAgentSkillDto;
import com.honorcloudmall.search.dto.ShoppingAgentSkillSaveRequest;
import com.honorcloudmall.search.mapper.MerchantAgentProfileMapper;
import com.honorcloudmall.search.mapper.MerchantAgentSkillMapper;
import com.honorcloudmall.search.service.agent.AgentExecutionContext;
import com.honorcloudmall.search.service.agent.AgentSystemPrompts;
import com.honorcloudmall.search.service.agent.OpenAiAgentOrchestrator;
import com.honorcloudmall.search.service.agent.merchant.MerchantAgentToolExecutor;
import com.honorcloudmall.search.service.agent.merchant.MerchantAgentToolPermissionService;
import com.honorcloudmall.search.service.agent.merchant.MerchantAgentToolSchemas;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MerchantAgentService {
  private static final List<AgentSkillTemplateDto> TEMPLATES = List.of(
      new AgentSkillTemplateDto("SHIP_FIRST", "优先发货", "有待发货订单时优先处理发货", Map.of()),
      new AgentSkillTemplateDto("LOW_STOCK_ALERT", "关注低库存", "主动提示低库存 SKU", Map.of()),
      new AgentSkillTemplateDto("REVIEW_RESPONSIVE", "重视评价", "差评优先建议回复", Map.of()),
      new AgentSkillTemplateDto("REVENUE_FOCUS", "看重成交", "汇报时强调成交额与待支付", Map.of()),
      new AgentSkillTemplateDto("CUSTOM", "自定义", "经营备注", Map.of("note", "")));

  private final MerchantAgentProfileMapper profileMapper;
  private final MerchantAgentSkillMapper skillMapper;
  private final OpenAiAgentOrchestrator orchestrator;
  private final MerchantAgentToolSchemas toolSchemas;
  private final MerchantAgentToolExecutor toolExecutor;
  private final MerchantAgentToolPermissionService permissionService;
  private final ObjectMapper objectMapper = new ObjectMapper();

  public MerchantAgentService(
      MerchantAgentProfileMapper profileMapper,
      MerchantAgentSkillMapper skillMapper,
      OpenAiAgentOrchestrator orchestrator,
      MerchantAgentToolSchemas toolSchemas,
      MerchantAgentToolExecutor toolExecutor,
      MerchantAgentToolPermissionService permissionService) {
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

  public AgentRunResponse runAgent(Long userId, String role, Long shopId, String query) {
    return runAgent(userId, role, shopId, query, List.of());
  }

  public AgentRunResponse runAgent(
      Long userId, String role, Long shopId, String query, List<AgentConversationMessage> history) {
    requireUser(userId);
    if (query == null || query.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请输入指令");
    }
    MerchantAgentProfile profile = loadOrCreateProfile(userId);
    String skillCtx = buildSkillContext(listEnabledSkills(userId), profile.getFocusSummary());
    String name = profile.getAgentName() != null ? profile.getAgentName() : "店铺助手";
    Set<String> allowed = permissionService.enabledToolNames(userId);
    String prompt = AgentSystemPrompts.merchantAgent(name, skillCtx, allowed);
    try {
      AgentExecutionContext.set(new AgentExecutionContext.State(userId, role, shopId));
      return orchestrator.runDelegated(
          userId, query.trim(), name, allowed, prompt, toolSchemas, toolExecutor::execute, history);
    } finally {
      AgentExecutionContext.clear();
    }
  }

  public ShoppingAgentProfileDto getProfile(Long userId) {
    requireUser(userId);
    MerchantAgentProfile p = loadOrCreateProfile(userId);
    return new ShoppingAgentProfileDto(p.getAgentName(), p.getFocusSummary());
  }

  @Transactional
  public ShoppingAgentProfileDto saveProfile(Long userId, ShoppingAgentProfileDto body) {
    requireUser(userId);
    MerchantAgentProfile p = loadOrCreateProfile(userId);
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
    return skillMapper.selectList(new LambdaQueryWrapper<MerchantAgentSkill>()
        .eq(MerchantAgentSkill::getUserId, userId)
        .orderByAsc(MerchantAgentSkill::getSortOrder)).stream().map(this::toDto).toList();
  }

  @Transactional
  public ShoppingAgentSkillDto saveSkill(Long userId, ShoppingAgentSkillSaveRequest request) {
    requireUser(userId);
    loadOrCreateProfile(userId);
    MerchantAgentSkill row = skillMapper.selectOne(new LambdaQueryWrapper<MerchantAgentSkill>()
        .eq(MerchantAgentSkill::getUserId, userId)
        .eq(MerchantAgentSkill::getSkillCode, request.skillCode()));
    if (row == null) {
      row = new MerchantAgentSkill();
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
    skillMapper.delete(new LambdaQueryWrapper<MerchantAgentSkill>()
        .eq(MerchantAgentSkill::getId, skillId)
        .eq(MerchantAgentSkill::getUserId, userId));
  }

  private MerchantAgentProfile loadOrCreateProfile(Long userId) {
    MerchantAgentProfile p = profileMapper.selectById(userId);
    if (p != null) {
      return p;
    }
    p = new MerchantAgentProfile();
    p.setUserId(userId);
    p.setAgentName("店铺助手");
    p.setFocusSummary("");
    profileMapper.insert(p);
    return p;
  }

  private List<MerchantAgentSkill> listEnabledSkills(Long userId) {
    return skillMapper.selectList(new LambdaQueryWrapper<MerchantAgentSkill>()
        .eq(MerchantAgentSkill::getUserId, userId)
        .eq(MerchantAgentSkill::getEnabled, 1)
        .orderByAsc(MerchantAgentSkill::getSortOrder));
  }

  private String buildSkillContext(List<MerchantAgentSkill> skills, String focus) {
    StringBuilder sb = new StringBuilder();
    if (focus != null && !focus.isBlank()) {
      sb.append("经营侧重：").append(focus.trim()).append("\n");
    }
    for (MerchantAgentSkill skill : skills) {
      Map<String, Object> cfg = readConfig(skill.getConfigJson());
      String note = cfg.get("note") instanceof String s ? s : null;
      if (note != null && !note.isBlank()) {
        sb.append("- ").append(skill.getTitle()).append("：").append(note).append("\n");
        continue;
      }
      switch (skill.getSkillCode()) {
        case "SHIP_FIRST" -> sb.append("- 优先处理待发货订单。\n");
        case "LOW_STOCK_ALERT" -> sb.append("- 主动检查并提示低库存。\n");
        case "REVIEW_RESPONSIVE" -> sb.append("- 重视买家评价与回复。\n");
        case "REVENUE_FOCUS" -> sb.append("- 汇报时强调成交额与转化。\n");
        default -> { }
      }
    }
    return sb.toString();
  }

  private ShoppingAgentSkillDto toDto(MerchantAgentSkill row) {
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
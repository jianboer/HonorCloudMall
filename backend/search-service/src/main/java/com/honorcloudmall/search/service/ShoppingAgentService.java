package com.honorcloudmall.search.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.search.domain.ShoppingAgentProfile;
import com.honorcloudmall.search.domain.ShoppingAgentSkill;
import com.honorcloudmall.search.dto.AgentConversationMessage;
import com.honorcloudmall.search.dto.AgentRunResponse;
import com.honorcloudmall.search.dto.AgentSkillTemplateDto;
import com.honorcloudmall.search.dto.AgentToolPermissionDto;
import com.honorcloudmall.search.dto.AgentToolPermissionSaveRequest;
import com.honorcloudmall.search.dto.ShoppingAgentChatResponse;
import com.honorcloudmall.search.dto.ShoppingAgentProfileDto;
import com.honorcloudmall.search.dto.ShoppingAgentSkillDto;
import com.honorcloudmall.search.dto.ShoppingAgentSkillSaveRequest;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.dto.RecommendForYouResponse;
import com.honorcloudmall.search.dto.RecommendItemDto;
import com.honorcloudmall.search.dto.ShoppingAssistantResponse;
import com.honorcloudmall.search.mapper.ShoppingAgentProfileMapper;
import com.honorcloudmall.search.mapper.ShoppingAgentSkillMapper;
import com.honorcloudmall.search.service.AgentSkillApplicator.ApplyResult;
import com.honorcloudmall.search.service.agent.AgentToolPermissionService;
import com.honorcloudmall.search.service.agent.AgentToolSchemas;
import com.honorcloudmall.search.service.agent.OpenAiAgentOrchestrator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShoppingAgentService {
  private static final List<AgentSkillTemplateDto> TEMPLATES = List.of(
      new AgentSkillTemplateDto("PRICE_FIRST", "看重价格", "推荐时优先低价、按价格从低到高", Map.of()),
      new AgentSkillTemplateDto("SALES_FIRST", "看重销量", "优先热卖与高口碑", Map.of()),
      new AgentSkillTemplateDto("NEW_FIRST", "追新品", "优先上架新品", Map.of()),
      new AgentSkillTemplateDto("BUDGET_CAP", "预算上限", "默认预算封顶（元）", Map.of("maxPrice", 2000)),
      new AgentSkillTemplateDto("CATEGORY_FOCUS", "常逛品类", "默认关注某类商品", Map.of("keyword", "手机")),
      new AgentSkillTemplateDto("CUSTOM", "自定义备注", "用自然语言描述偏好，供大模型参考", Map.of("note", "")));

  private final ShoppingAgentProfileMapper profileMapper;
  private final ShoppingAgentSkillMapper skillMapper;
  private final ShoppingAssistantService assistantService;
  private final AgentSkillApplicator skillApplicator;
  private final OpenAiAgentOrchestrator agentOrchestrator;
  private final AgentToolSchemas agentToolSchemas;
  private final AgentToolPermissionService toolPermissionService;
  private final ProfileRecommendService profileRecommendService;
  private final ObjectMapper objectMapper = new ObjectMapper();

  public ShoppingAgentService(
      ShoppingAgentProfileMapper profileMapper,
      ShoppingAgentSkillMapper skillMapper,
      ShoppingAssistantService assistantService,
      AgentSkillApplicator skillApplicator,
      OpenAiAgentOrchestrator agentOrchestrator,
      AgentToolSchemas agentToolSchemas,
      AgentToolPermissionService toolPermissionService,
      ProfileRecommendService profileRecommendService) {
    this.profileMapper = profileMapper;
    this.skillMapper = skillMapper;
    this.assistantService = assistantService;
    this.skillApplicator = skillApplicator;
    this.agentOrchestrator = agentOrchestrator;
    this.agentToolSchemas = agentToolSchemas;
    this.toolPermissionService = toolPermissionService;
    this.profileRecommendService = profileRecommendService;
  }

  public List<AgentSkillTemplateDto> templates() {
    return TEMPLATES;
  }

  public List<Map<String, Object>> listTools() {
    return agentToolSchemas.toolCatalog();
  }

  public List<AgentToolPermissionDto> getToolPermissions(Long userId) {
    return toolPermissionService.listForUser(userId);
  }

  public List<AgentToolPermissionDto> saveToolPermissions(Long userId, AgentToolPermissionSaveRequest request) {
    return toolPermissionService.save(userId, request);
  }

  public AgentRunResponse runAgent(Long userId, String query) {
    return runAgent(userId, query, List.of());
  }

  public AgentRunResponse runAgent(Long userId, String query, List<AgentConversationMessage> history) {
    requireUser(userId);
    if (query == null || query.isBlank()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请输入指令");
    }
    ShoppingAgentProfile profile = loadOrCreateProfile(userId);
    List<ShoppingAgentSkill> skills = listEnabledSkills(userId);
    String skillCtx = skillApplicator.buildPromptContext(skills, profile.getFocusSummary());
    String name = profile.getAgentName() != null ? profile.getAgentName() : "荣耀导购 Agent";
    Set<String> allowed = toolPermissionService.enabledToolNames(userId);
    return agentOrchestrator.run(userId, query.trim(), name, skillCtx, allowed, history);
  }

  public ShoppingAgentChatResponse chat(Long userId, String query) {
    return chat(userId, query, List.of());
  }

  public ShoppingAgentChatResponse chat(Long userId, String query, List<AgentConversationMessage> history) {
    ShoppingAgentProfile profile = userId != null ? loadOrCreateProfile(userId) : null;
    List<ShoppingAgentSkill> skills =
        userId != null ? listEnabledSkills(userId) : List.of();
    String focus = profile != null ? profile.getFocusSummary() : null;
    String skillCtx = skillApplicator.buildPromptContext(skills, focus);
    String agentName = profile != null && profile.getAgentName() != null
        ? profile.getAgentName()
        : "荣耀导购 Agent";

    if (userId != null && looksLikeProfileRecommend(query)) {
      RecommendForYouResponse rec = profileRecommendService.recommendForYou(userId, 8);
      List<SearchProductIndex> items = toIndexList(rec.items());
      String explanation = rec.explanation();
      if (!rec.relatedTags().isEmpty()) {
        explanation = explanation + " 关联兴趣：" + String.join("、", rec.relatedTags()) + "。";
      }
      return new ShoppingAgentChatResponse(
          agentName,
          "agent-profile-recommend",
          explanation,
          Map.of("profileTags", rec.profileTags(), "relatedTags", rec.relatedTags()),
          List.of(),
          items);
    }

    ShoppingAssistantResponse parsed = assistantService.ask(query, skillCtx, Map.of(), history);
    ApplyResult merged = skillApplicator.mergeIntoFilters(parsed.parsedFilters(), skills);
    ShoppingAssistantResponse core = assistantService.searchOnly(
        query, merged.filters(), parsed.mode(), parsed.explanation());
    String explanation = core.explanation();
    if (!merged.appliedSkillTitles().isEmpty() && core.recommendations() != null && !core.recommendations().isEmpty()) {
      explanation = explanation + " 已应用 Skill：" + String.join("、", merged.appliedSkillTitles()) + "。";
    }
    List<SearchProductIndex> recs = core.recommendations() != null ? core.recommendations() : List.of();
    if (userId != null && recs.isEmpty()) {
      RecommendForYouResponse fallback = profileRecommendService.recommendForYou(userId, 6);
      if (!fallback.items().isEmpty()) {
        explanation = explanation + " " + fallback.explanation();
        recs = toIndexList(fallback.items());
      }
    }
    return new ShoppingAgentChatResponse(
        agentName,
        core.mode(),
        explanation,
        merged.filters(),
        merged.appliedSkillTitles(),
        recs);
  }

  private static boolean looksLikeProfileRecommend(String query) {
    if (query == null || query.isBlank()) {
      return false;
    }
    String q = query.trim();
    return q.contains("猜你喜欢")
        || q.contains("为我推荐")
        || q.contains("推荐点")
        || q.contains("根据我的兴趣")
        || q.contains("关联推荐")
        || q.equals("推荐")
        || q.equals("推荐一下")
        || q.contains("有什么推荐");
  }

  private static List<SearchProductIndex> toIndexList(List<RecommendItemDto> items) {
    List<SearchProductIndex> out = new ArrayList<>();
    if (items == null) {
      return out;
    }
    for (RecommendItemDto item : items) {
      SearchProductIndex p = new SearchProductIndex();
      p.setProductId(item.productId());
      p.setName(item.name());
      p.setSubtitle(item.subtitle() != null ? item.subtitle() : item.reason());
      p.setMinPrice(item.minPrice());
      p.setSalesCount(item.salesCount());
      p.setCoverUrl(item.coverUrl());
      out.add(p);
    }
    return out;
  }

  public ShoppingAgentProfileDto getProfile(Long userId) {
    requireUser(userId);
    ShoppingAgentProfile p = loadOrCreateProfile(userId);
    return new ShoppingAgentProfileDto(p.getAgentName(), p.getFocusSummary());
  }

  @Transactional
  public ShoppingAgentProfileDto saveProfile(Long userId, ShoppingAgentProfileDto body) {
    requireUser(userId);
    ShoppingAgentProfile p = loadOrCreateProfile(userId);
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
    List<ShoppingAgentSkill> rows = skillMapper.selectList(new LambdaQueryWrapper<ShoppingAgentSkill>()
        .eq(ShoppingAgentSkill::getUserId, userId)
        .orderByAsc(ShoppingAgentSkill::getSortOrder)
        .orderByAsc(ShoppingAgentSkill::getId));
    List<ShoppingAgentSkillDto> out = new ArrayList<>();
    for (ShoppingAgentSkill row : rows) {
      out.add(toDto(row));
    }
    return out;
  }

  @Transactional
  public ShoppingAgentSkillDto saveSkill(Long userId, ShoppingAgentSkillSaveRequest request) {
    requireUser(userId);
    loadOrCreateProfile(userId);
    ShoppingAgentSkill row = skillMapper.selectOne(new LambdaQueryWrapper<ShoppingAgentSkill>()
        .eq(ShoppingAgentSkill::getUserId, userId)
        .eq(ShoppingAgentSkill::getSkillCode, request.skillCode()));
    if (row == null) {
      row = new ShoppingAgentSkill();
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
    requireUser(userId);
    skillMapper.delete(new LambdaQueryWrapper<ShoppingAgentSkill>()
        .eq(ShoppingAgentSkill::getId, skillId)
        .eq(ShoppingAgentSkill::getUserId, userId));
  }

  @Transactional
  public ShoppingAgentSkillDto learnFromLastQuery(Long userId, String query, Map<String, Object> parsedFilters) {
    requireUser(userId);
    String note = "类似需求：" + (query != null ? query : "");
    if (parsedFilters != null && !parsedFilters.isEmpty()) {
      note = note + "；解析条件：" + parsedFilters;
    }
    return saveSkill(userId, new ShoppingAgentSkillSaveRequest(
        "CUSTOM_" + System.currentTimeMillis(),
        "对话偏好「" + truncate(query, 20) + "」",
        Map.of("note", note),
        true,
        50));
  }

  private ShoppingAgentProfile loadOrCreateProfile(Long userId) {
    ShoppingAgentProfile p = profileMapper.selectById(userId);
    if (p != null) {
      return p;
    }
    p = new ShoppingAgentProfile();
    p.setUserId(userId);
    p.setAgentName("我的导购 Agent");
    p.setFocusSummary("");
    profileMapper.insert(p);
    return p;
  }

  private List<ShoppingAgentSkill> listEnabledSkills(Long userId) {
    return skillMapper.selectList(new LambdaQueryWrapper<ShoppingAgentSkill>()
        .eq(ShoppingAgentSkill::getUserId, userId)
        .eq(ShoppingAgentSkill::getEnabled, 1)
        .orderByAsc(ShoppingAgentSkill::getSortOrder));
  }

  private ShoppingAgentSkillDto toDto(ShoppingAgentSkill row) {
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
    if (config == null || config.isEmpty()) {
      return "{}";
    }
    try {
      return objectMapper.writeValueAsString(config);
    } catch (Exception ex) {
      return "{}";
    }
  }

  private static void requireUser(Long userId) {
    if (userId == null) {
      throw new BusinessException(ErrorCodes.UNAUTHORIZED, "请先登录以管理导购 Agent");
    }
  }

  private static String truncate(String s, int max) {
    if (s == null) {
      return "";
    }
    return s.length() <= max ? s : s.substring(0, max) + "…";
  }
}
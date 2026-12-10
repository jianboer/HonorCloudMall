package com.honorcloudmall.search.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.honorcloudmall.search.domain.ShoppingAgentSkill;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class AgentSkillApplicator {
  private final ObjectMapper objectMapper = new ObjectMapper();

  public String buildPromptContext(List<ShoppingAgentSkill> skills, String focusSummary) {
    StringBuilder sb = new StringBuilder();
    if (focusSummary != null && !focusSummary.isBlank()) {
      sb.append("用户画像：").append(focusSummary.trim()).append("\n");
    }
    for (ShoppingAgentSkill skill : enabled(skills)) {
      Map<String, Object> cfg = readConfig(skill);
      String note = cfg.get("note") instanceof String s ? s : null;
      if (note != null && !note.isBlank()) {
        sb.append("- ").append(skill.getTitle()).append("：").append(note).append("\n");
        continue;
      }
      switch (skill.getSkillCode()) {
        case "PRICE_FIRST" -> sb.append("- 用户更看重低价，排序优先价格从低到高。\n");
        case "SALES_FIRST" -> sb.append("- 用户更看重销量与口碑，排序优先销量。\n");
        case "NEW_FIRST" -> sb.append("- 用户偏好新品上架。\n");
        case "CATEGORY_FOCUS" -> {
          Object kw = cfg.get("keyword");
          if (kw != null) {
            sb.append("- 用户常逛品类/关键词：").append(kw).append("\n");
          }
        }
        case "BUDGET_CAP" -> {
          Object max = cfg.get("maxPrice");
          if (max != null) {
            sb.append("- 用户默认预算上限约 ").append(max).append(" 元。\n");
          }
        }
        default -> sb.append("- ").append(skill.getTitle()).append("\n");
      }
    }
    return sb.toString().trim();
  }

  public ApplyResult mergeIntoFilters(Map<String, Object> filters, List<ShoppingAgentSkill> skills) {
    Map<String, Object> merged = new HashMap<>(filters != null ? filters : Map.of());
    List<String> applied = new ArrayList<>();
    for (ShoppingAgentSkill skill : enabled(skills)) {
      Map<String, Object> cfg = readConfig(skill);
      switch (skill.getSkillCode()) {
        case "PRICE_FIRST" -> {
          if (!merged.containsKey("sort")) {
            merged.put("sort", 3);
          }
          applied.add(skill.getTitle());
        }
        case "SALES_FIRST" -> {
          if (!merged.containsKey("sort")) {
            merged.put("sort", 2);
          }
          applied.add(skill.getTitle());
        }
        case "NEW_FIRST" -> {
          if (!merged.containsKey("sort")) {
            merged.put("sort", 1);
          }
          applied.add(skill.getTitle());
        }
        case "CATEGORY_FOCUS" -> {
          Object kw = cfg.get("keyword");
          if (kw instanceof String s && !s.isBlank() && !merged.containsKey("keyword")) {
            merged.put("keyword", s);
            applied.add(skill.getTitle());
          }
        }
        case "BUDGET_CAP" -> {
          BigDecimal cap = toBigDecimal(cfg.get("maxPrice"));
          if (cap != null) {
            BigDecimal existing = toBigDecimal(merged.get("maxPrice"));
            if (existing == null || cap.compareTo(existing) < 0) {
              merged.put("maxPrice", cap);
            }
            applied.add(skill.getTitle());
          }
        }
        case "CUSTOM" -> applied.add(skill.getTitle());
        default -> {
          if (skill.getSkillCode() != null && skill.getSkillCode().startsWith("CUSTOM_")) {
            applied.add(skill.getTitle());
          }
        }
      }
    }
    if (!merged.containsKey("sort")) {
      merged.put("sort", 0);
    }
    return new ApplyResult(merged, applied);
  }

  private List<ShoppingAgentSkill> enabled(List<ShoppingAgentSkill> skills) {
    if (skills == null) {
      return List.of();
    }
    return skills.stream()
        .filter(s -> s.getEnabled() == null || s.getEnabled() == 1)
        .sorted((a, b) -> Integer.compare(
            a.getSortOrder() != null ? a.getSortOrder() : 0,
            b.getSortOrder() != null ? b.getSortOrder() : 0))
        .toList();
  }

  private Map<String, Object> readConfig(ShoppingAgentSkill skill) {
    if (skill.getConfigJson() == null || skill.getConfigJson().isBlank()) {
      return Map.of();
    }
    try {
      return objectMapper.readValue(skill.getConfigJson(), new TypeReference<>() {});
    } catch (Exception ex) {
      return Map.of();
    }
  }

  private static BigDecimal toBigDecimal(Object v) {
    if (v == null) {
      return null;
    }
    if (v instanceof BigDecimal bd) {
      return bd;
    }
    if (v instanceof Number n) {
      return BigDecimal.valueOf(n.doubleValue());
    }
    try {
      return new BigDecimal(v.toString());
    } catch (NumberFormatException ex) {
      return null;
    }
  }

  public record ApplyResult(Map<String, Object> filters, List<String> appliedSkillTitles) {}
}
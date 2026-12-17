package com.honorcloudmall.search.service.impl;

import com.honorcloudmall.search.service.OpenAiShoppingParser;
import com.honorcloudmall.search.service.RuleBasedShoppingParser;
import com.honorcloudmall.search.service.ProductSearchService;
import com.honorcloudmall.search.service.ShoppingAssistantService;

import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.dto.AgentConversationMessage;
import com.honorcloudmall.search.dto.ShoppingAssistantResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ShoppingAssistantServiceImpl implements ShoppingAssistantService {
  private final RuleBasedShoppingParser ruleParser;
  private final OpenAiShoppingParser openAiParser;
  private final ProductSearchService productSearchService;

  public ShoppingAssistantServiceImpl(
      RuleBasedShoppingParser ruleParser,
      OpenAiShoppingParser openAiParser,
      ProductSearchService productSearchService) {
    this.ruleParser = ruleParser;
    this.openAiParser = openAiParser;
    this.productSearchService = productSearchService;
  }

  @Override
  public ShoppingAssistantResponse ask(String query) {
    return ask(query, null, Map.of());
  }

  /** 仅按已解析条件检索（供 Agent 在合并 Skill 后二次检索） */
  public ShoppingAssistantResponse searchOnly(
      String query, Map<String, Object> filters, String mode, String explanation) {
    return finishSearch(query, filters, mode, explanation);
  }

  @Override
  public ShoppingAssistantResponse ask(String query, String skillPromptContext, Map<String, Object> preMergedFilters) {
    return ask(query, skillPromptContext, preMergedFilters, List.of());
  }

  public ShoppingAssistantResponse ask(
      String query,
      String skillPromptContext,
      Map<String, Object> preMergedFilters,
      List<AgentConversationMessage> history) {
    Map<String, Object> filters;
    String mode;
    String explanation;
    try {
      if (openAiParser.isConfigured()) {
        filters = openAiParser.parse(query, skillPromptContext, history);
        mode = "agent-openai";
        explanation = "导购 Agent 已结合对话上下文与偏好理解需求，并匹配在售商品。";
      } else {
        filters = ruleParser.parse(query);
        mode = "agent-rules";
        explanation = "导购 Agent 已结合您的偏好与规则解析（可配置 OPENAI_API_KEY 启用大模型）。";
      }
    } catch (Exception ex) {
      filters = ruleParser.parse(query);
      mode = "agent-rules-fallback";
      explanation = "大模型暂不可用，已回退规则解析：" + ex.getMessage();
    }
    if (preMergedFilters != null && !preMergedFilters.isEmpty()) {
      java.util.HashMap<String, Object> merged = new java.util.HashMap<>(filters);
      preMergedFilters.forEach((k, v) -> {
        if (v != null && (!merged.containsKey(k) || isSoftKey(k))) {
          merged.put(k, v);
        }
      });
      if (preMergedFilters.containsKey("sort") && merged.get("sort") == null) {
        merged.put("sort", preMergedFilters.get("sort"));
      }
      filters = merged;
    }
    return finishSearch(query, filters, mode, explanation);
  }

  private static boolean isSoftKey(String key) {
    return "sort".equals(key) || "maxPrice".equals(key) || "minPrice".equals(key) || "keyword".equals(key);
  }

  private ShoppingAssistantResponse finishSearch(
      String query, Map<String, Object> filters, String mode, String explanation) {
    String keyword = (String) filters.get("keyword");
    BigDecimal minPrice = toBigDecimal(filters.get("minPrice"));
    BigDecimal maxPrice = toBigDecimal(filters.get("maxPrice"));
    Integer sort = filters.get("sort") instanceof Number n ? n.intValue() : 0;
    PageResult<SearchProductIndex> page = productSearchService.search(
        keyword, null, null, null, minPrice, maxPrice, sort, 1, 6);
    List<SearchProductIndex> rec = page.records() != null ? page.records() : List.of();
    if (rec.isEmpty()) {
      explanation = buildNoMatchMessage(query, keyword, minPrice, maxPrice);
    }
    return new ShoppingAssistantResponse(mode, explanation, filters, rec);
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

  private static String buildNoMatchMessage(
      String query, String keyword, BigDecimal minPrice, BigDecimal maxPrice) {
    String q = query != null ? query.trim() : "";
    if (keyword != null && !keyword.isBlank()) {
      return "未找到与「" + keyword + "」相关的在售商品，请换个关键词或放宽条件后再试。";
    }
    if (minPrice != null || maxPrice != null) {
      return "当前价格区间内没有匹配的在售商品，请调整预算描述后重试。";
    }
    if (!q.isEmpty()) {
      return "未找到与「" + q + "」相关的在售商品，请换个说法后再试。";
    }
    return "未找到相关商品，请补充需求描述（如品类、预算、用途）后再试。";
  }
}
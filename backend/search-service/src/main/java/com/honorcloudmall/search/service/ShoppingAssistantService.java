package com.honorcloudmall.search.service;

import com.honorcloudmall.common.core.result.PageResult;
import com.honorcloudmall.search.domain.SearchProductIndex;
import com.honorcloudmall.search.dto.ShoppingAssistantResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ShoppingAssistantService {
  private final RuleBasedShoppingParser ruleParser;
  private final OpenAiShoppingParser openAiParser;
  private final ProductSearchService productSearchService;

  public ShoppingAssistantService(
      RuleBasedShoppingParser ruleParser,
      OpenAiShoppingParser openAiParser,
      ProductSearchService productSearchService) {
    this.ruleParser = ruleParser;
    this.openAiParser = openAiParser;
    this.productSearchService = productSearchService;
  }

  public ShoppingAssistantResponse ask(String query) {
    Map<String, Object> filters;
    String mode;
  String explanation;
    try {
      if (openAiParser.isConfigured()) {
        filters = openAiParser.parse(query);
        mode = "openai";
        explanation = "已用大模型理解您的需求，并匹配商城在售 SKU。";
      } else {
        filters = ruleParser.parse(query);
        mode = "rules";
        explanation = "未配置 OpenAI，已使用关键词/价格规则解析（可设置环境变量 OPENAI_API_KEY 或 honor.ai.openai-api-key）。";
      }
    } catch (Exception ex) {
      filters = ruleParser.parse(query);
      mode = "rules-fallback";
      explanation = "大模型暂不可用，已回退规则解析：" + ex.getMessage();
    }
    String keyword = (String) filters.get("keyword");
    BigDecimal minPrice = (BigDecimal) filters.get("minPrice");
    BigDecimal maxPrice = (BigDecimal) filters.get("maxPrice");
    Integer sort = filters.get("sort") instanceof Number n ? n.intValue() : 0;
    PageResult<SearchProductIndex> page = productSearchService.search(
        keyword, null, null, null, minPrice, maxPrice, sort, 1, 6);
    List<SearchProductIndex> rec = page.records() != null ? page.records() : List.of();
    if (rec.isEmpty()) {
      String hint = buildNoMatchMessage(query, keyword, minPrice, maxPrice);
      explanation = hint;
    }
    return new ShoppingAssistantResponse(mode, explanation, filters, rec);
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
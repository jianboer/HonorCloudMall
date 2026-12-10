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
    if (rec.isEmpty() && keyword != null) {
      page = productSearchService.search(null, null, null, null, minPrice, maxPrice, sort, 1, 6);
      rec = page.records() != null ? page.records() : List.of();
    }
    return new ShoppingAssistantResponse(mode, explanation, filters, rec);
  }
}
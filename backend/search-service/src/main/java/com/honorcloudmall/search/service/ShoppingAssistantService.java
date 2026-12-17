package com.honorcloudmall.search.service;

import com.honorcloudmall.search.dto.AgentConversationMessage;
import com.honorcloudmall.search.dto.ShoppingAssistantResponse;
import java.util.List;
import java.util.Map;

public interface ShoppingAssistantService {

  ShoppingAssistantResponse ask(String query);

  ShoppingAssistantResponse searchOnly(
      String query, Map<String, Object> filters, String mode, String explanation);

  ShoppingAssistantResponse ask(String query, String skillPromptContext, Map<String, Object> preMergedFilters);

  ShoppingAssistantResponse ask(
      String query,
      String skillPromptContext,
      Map<String, Object> preMergedFilters,
      List<AgentConversationMessage> history);
}

package com.honorcloudmall.search.service.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.search.dto.AgentConversationMessage;
import com.honorcloudmall.search.dto.AgentRunResponse;
import com.honorcloudmall.search.dto.AgentToolStepDto;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OpenAiAgentOrchestrator {
  /** 控制轮次，避免整次 /run 超过网关/前端超时 */
  private static final int MAX_STEPS = 6;

  private final AgentToolExecutor toolExecutor;
  private final AgentToolSchemas toolSchemas;
  private final ObjectMapper objectMapper = new ObjectMapper();
  private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

  @Value("${honor.ai.openai-api-key:}")
  private String apiKey;

  @Value("${honor.ai.openai-base-url:https://api.openai.com/v1}")
  private String baseUrl;

  @Value("${honor.ai.openai-model:gpt-4o-mini}")
  private String model;

  public OpenAiAgentOrchestrator(AgentToolExecutor toolExecutor, AgentToolSchemas toolSchemas) {
    this.toolExecutor = toolExecutor;
    this.toolSchemas = toolSchemas;
  }

  public boolean isConfigured() {
    return apiKey != null && !apiKey.isBlank();
  }

  @FunctionalInterface
  public interface ToolRunner {
    String execute(String toolName, String argumentsJson, Long userId);
  }

  public AgentRunResponse run(
      Long userId,
      String userMessage,
      String agentName,
      String skillContext,
      Set<String> allowedTools,
      List<AgentConversationMessage> history) {
    String systemPrompt = AgentSystemPrompts.shoppingAgent(agentName, skillContext, allowedTools);
    return runDelegated(
        userId,
        userMessage,
        agentName,
        allowedTools,
        systemPrompt,
        toolSchemas,
        toolExecutor::execute,
        history);
  }

  public AgentRunResponse runDelegated(
      Long userId,
      String userMessage,
      String agentName,
      Set<String> allowedTools,
      String systemPrompt,
      AgentToolSchemas schemas,
      ToolRunner toolRunner) {
    return runDelegated(
        userId, userMessage, agentName, allowedTools, systemPrompt, schemas, toolRunner, List.of());
  }

  public AgentRunResponse runDelegated(
      Long userId,
      String userMessage,
      String agentName,
      Set<String> allowedTools,
      String systemPrompt,
      AgentToolSchemas schemas,
      ToolRunner toolRunner,
      List<AgentConversationMessage> history) {
    if (!isConfigured()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "须配置 OPENAI_API_KEY 才能使用工具型 Agent");
    }
    if (allowedTools == null || allowedTools.isEmpty()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "请在 Agent 权限设置中至少开启一项工具");
    }
    List<Map<String, Object>> messages = new ArrayList<>();
    messages.add(Map.of("role", "system", "content", systemPrompt));
    appendHistory(messages, history);
    messages.add(Map.of("role", "user", "content", userMessage));
    List<AgentToolStepDto> steps = new ArrayList<>();
    String reply = "";
    for (int step = 0; step < MAX_STEPS; step++) {
      JsonNode choice = chatCompletion(messages, allowedTools, schemas);
      JsonNode message = choice.path("message");
      String finish = choice.path("finish_reason").asText("");
      if (message.hasNonNull("content")) {
        reply = message.path("content").asText("");
      }
      if (!message.has("tool_calls") || message.get("tool_calls").isEmpty()) {
        break;
      }
      @SuppressWarnings("unchecked")
      Map<String, Object> assistantMsg = objectMapper.convertValue(message, Map.class);
      // 部分兼容网关不允许 content=null + tool_calls
      if (assistantMsg.get("content") == null) {
        assistantMsg.put("content", "");
      }
      messages.add(assistantMsg);
      for (JsonNode call : message.get("tool_calls")) {
        String id = call.path("id").asText();
        String name = call.path("function").path("name").asText();
        String args = call.path("function").path("arguments").asText("");
        String result;
        try {
          result = toolRunner.execute(name, args, userId);
        } catch (Exception ex) {
          String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
          result = "{\"error\":\"" + msg.replace("\"", "'") + "\"}";
        }
        steps.add(new AgentToolStepDto(name, args, truncate(result, 500)));
        messages.add(Map.of(
            "role", "tool",
            "tool_call_id", id,
            "content", result));
      }
      if ("stop".equals(finish) && message.get("tool_calls").isEmpty()) {
        break;
      }
    }
    if (reply.isBlank()) {
      reply = steps.isEmpty() ? "暂时无法完成请求，请换个说法试试。" : "已执行相关操作，请查看步骤结果。";
    }
    return new AgentRunResponse(agentName, reply, steps, schemas.toolCatalog());
  }

  private JsonNode chatCompletion(List<Map<String, Object>> messages, Set<String> allowedTools, AgentToolSchemas schemas) {
    try {
      Map<String, Object> body = new HashMap<>();
      body.put("model", model);
      body.put("messages", messages);
      body.put("tools", schemas.openAiTools(allowedTools));
      body.put("tool_choice", "auto");
      body.put("temperature", 0.2);
      String json = objectMapper.writeValueAsString(body);
      HttpRequest req = HttpRequest.newBuilder()
          .uri(URI.create(baseUrl.replaceAll("/$", "") + "/chat/completions"))
          .timeout(Duration.ofSeconds(60))
          .header("Authorization", "Bearer " + apiKey)
          .header("Content-Type", "application/json")
          .POST(HttpRequest.BodyPublishers.ofString(json))
          .build();
      HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
      if (resp.statusCode() >= 400) {
        throw new IllegalStateException("OpenAI HTTP " + resp.statusCode() + " " + resp.body());
      }
      JsonNode root = objectMapper.readTree(resp.body());
      return root.path("choices").path(0);
    } catch (BusinessException ex) {
      throw ex;
    } catch (Exception ex) {
      throw new BusinessException(ErrorCodes.INTERNAL, "大模型调用失败: " + ex.getMessage());
    }
  }

  private static void appendHistory(List<Map<String, Object>> messages, List<AgentConversationMessage> history) {
    if (history == null || history.isEmpty()) {
      return;
    }
    int start = Math.max(0, history.size() - 12);
    for (int i = start; i < history.size(); i++) {
      AgentConversationMessage msg = history.get(i);
      if (msg == null || msg.content() == null || msg.content().isBlank()) {
        continue;
      }
      String role = msg.role() == null ? "user" : msg.role().trim().toLowerCase(Locale.ROOT);
      if (!"user".equals(role) && !"assistant".equals(role) && !"system".equals(role)) {
        role = "user";
      }
      // 系统提示已单独注入，忽略历史里的 system
      if ("system".equals(role)) {
        continue;
      }
      messages.add(Map.of("role", role, "content", truncate(msg.content().trim(), 2000)));
    }
  }

  private static String truncate(String s, int max) {
    if (s == null) {
      return "";
    }
    return s.length() <= max ? s : s.substring(0, max) + "…";
  }
}
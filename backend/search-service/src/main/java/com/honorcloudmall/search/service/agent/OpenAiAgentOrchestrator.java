package com.honorcloudmall.search.service.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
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
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OpenAiAgentOrchestrator {
  private static final int MAX_STEPS = 8;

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

  public AgentRunResponse run(Long userId, String userMessage, String agentName, String skillContext) {
    if (!isConfigured()) {
      throw new BusinessException(ErrorCodes.BAD_REQUEST, "须配置 OPENAI_API_KEY 才能使用工具型 Agent");
    }
    List<Map<String, Object>> messages = new ArrayList<>();
    messages.add(Map.of(
        "role", "system",
        "content", buildSystemPrompt(agentName, skillContext)));
    messages.add(Map.of("role", "user", "content", userMessage));
    List<AgentToolStepDto> steps = new ArrayList<>();
    String reply = "";
    for (int step = 0; step < MAX_STEPS; step++) {
      JsonNode choice = chatCompletion(messages);
      JsonNode message = choice.path("message");
      String finish = choice.path("finish_reason").asText("");
      if (message.hasNonNull("content")) {
        reply = message.path("content").asText("");
      }
      if (!message.has("tool_calls") || message.get("tool_calls").isEmpty()) {
        break;
      }
      messages.add(objectMapper.convertValue(message, Map.class));
      for (JsonNode call : message.get("tool_calls")) {
        String id = call.path("id").asText();
        String name = call.path("function").path("name").asText();
        String args = call.path("function").path("arguments").asText("");
        String result;
        try {
          result = toolExecutor.execute(name, args, userId);
        } catch (Exception ex) {
          result = "{\"error\":\"" + ex.getMessage().replace("\"", "'") + "\"}";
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
    return new AgentRunResponse(agentName, reply, steps, toolSchemas.toolCatalog());
  }

  private JsonNode chatCompletion(List<Map<String, Object>> messages) {
    try {
      Map<String, Object> body = new HashMap<>();
      body.put("model", model);
      body.put("messages", messages);
      body.put("tools", toolSchemas.openAiTools());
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

  private static String buildSystemPrompt(String agentName, String skillContext) {
    StringBuilder sb = new StringBuilder();
    sb.append("你是 HonorCloudMall 的导购 Agent「").append(agentName).append("」。");
    sb.append("你可以调用工具完成搜商品、看 SKU、加购、下单、支付（模拟）。");
    sb.append("规则：1) 下单前先用 get_product_detail 确认 skuId；2) 无地址则 list_addresses；");
    sb.append("3) 创建订单后可 pay_order；4) 用中文简洁回复用户。");
    if (skillContext != null && !skillContext.isBlank()) {
      sb.append("\n用户 Skill 偏好：\n").append(skillContext);
    }
    return sb.toString();
  }

  private static String truncate(String s, int max) {
    if (s == null) {
      return "";
    }
    return s.length() <= max ? s : s.substring(0, max) + "…";
  }
}
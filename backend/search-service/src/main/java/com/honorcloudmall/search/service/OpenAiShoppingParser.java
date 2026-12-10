package com.honorcloudmall.search.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OpenAiShoppingParser {
  private final ObjectMapper objectMapper = new ObjectMapper();
  private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

  @Value("${honor.ai.openai-api-key:}")
  private String apiKey;

  @Value("${honor.ai.openai-base-url:https://api.openai.com/v1}")
  private String baseUrl;

  @Value("${honor.ai.openai-model:gpt-4o-mini}")
  private String model;

  public boolean isConfigured() {
    return apiKey != null && !apiKey.isBlank();
  }

  public Map<String, Object> parse(String userQuery) throws Exception {
    return parse(userQuery, null);
  }

  public Map<String, Object> parse(String userQuery, String agentSkillContext) throws Exception {
    String skillBlock = agentSkillContext != null && !agentSkillContext.isBlank()
        ? "\n用户长期偏好（Skill，请融入解析）：\n" + agentSkillContext + "\n"
        : "";
    String prompt = """
        你是电商搜索助手。把用户需求转成 JSON，字段可选：keyword(string), minPrice(number), maxPrice(number), sort(number 0相关1新品2销量3价升4价降), brandHint(string)。
        仅输出 JSON，不要 markdown。%s用户需求：%s
        """.formatted(skillBlock, userQuery);
    String body = objectMapper.writeValueAsString(Map.of(
        "model", model,
        "messages", java.util.List.of(Map.of("role", "user", "content", prompt)),
        "temperature", 0.2));
    HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl.replaceAll("/$", "") + "/chat/completions"))
        .timeout(Duration.ofSeconds(20))
        .header("Authorization", "Bearer " + apiKey)
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(body))
        .build();
    HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
    if (resp.statusCode() >= 400) {
      throw new IllegalStateException("OpenAI HTTP " + resp.statusCode());
    }
    JsonNode root = objectMapper.readTree(resp.body());
    String content = root.path("choices").path(0).path("message").path("content").asText("");
    content = content.replace("```json", "").replace("```", "").trim();
    JsonNode json = objectMapper.readTree(content);
    Map<String, Object> out = new HashMap<>();
    if (json.hasNonNull("keyword")) {
      out.put("keyword", json.get("keyword").asText());
    }
    if (json.has("maxPrice")) {
      out.put("maxPrice", new BigDecimal(json.get("maxPrice").asText()));
    }
    if (json.has("minPrice")) {
      out.put("minPrice", new BigDecimal(json.get("minPrice").asText()));
    }
    if (json.has("sort")) {
      out.put("sort", json.get("sort").asInt());
    }
    return out;
  }
}
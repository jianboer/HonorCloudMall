package com.honorcloudmall.gateway.health;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/admin")
public class AggregateHealthController {
  private static final List<String> SERVICES = List.of(
      "identity-service",
      "product-service",
      "inventory-service",
      "trade-service",
      "promotion-service",
      "aftersale-service");

  private final WebClient webClient;

  public AggregateHealthController(WebClient.Builder builder) {
    this.webClient = builder.build();
  }

  @GetMapping("/health")
  public Mono<Map<String, Object>> aggregate(@RequestHeader(value = ServiceConstants.HEADER_USER_ROLE, required = false) String role) {
    if (!ServiceConstants.ROLE_ADMIN.equals(role)) {
      return Mono.just(Map.of("code", 403, "message", "需要管理员权限"));
    }
    return Flux.fromIterable(SERVICES)
        .flatMap(this::probe)
        .collectList()
        .map(list -> {
          Map<String, Object> out = new LinkedHashMap<>();
          out.put("gateway", "UP");
          for (Map<String, String> row : list) {
            out.put(row.get("service"), row.get("status"));
          }
          return out;
        });
  }

  private Mono<Map<String, String>> probe(String serviceId) {
    return webClient.get()
        .uri("http://" + serviceId + "/actuator/health")
        .retrieve()
        .bodyToMono(String.class)
        .map(body -> Map.of("service", serviceId, "status", body.contains("\"UP\"") ? "UP" : "DOWN"))
        .onErrorResume(ex -> Mono.just(Map.of("service", serviceId, "status", "DOWN")));
  }
}
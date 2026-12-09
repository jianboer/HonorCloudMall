package com.honorcloudmall.gateway.health;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.security.JwtProperties;
import com.honorcloudmall.common.security.JwtUtils;
import io.jsonwebtoken.Claims;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpHeaders;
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
      "aftersale-service",
      "search-service");

  private final WebClient webClient;
  private final DiscoveryClient discoveryClient;
  private final JwtProperties jwtProperties;

  public AggregateHealthController(
      WebClient.Builder builder,
      DiscoveryClient discoveryClient,
      JwtProperties jwtProperties) {
    this.webClient = builder.build();
    this.discoveryClient = discoveryClient;
    this.jwtProperties = jwtProperties;
  }

  @GetMapping("/health")
  public Mono<Map<String, Object>> aggregate(
      @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String auth) {
    if (!isAdmin(auth)) {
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

  private boolean isAdmin(String auth) {
    if (auth == null || !auth.startsWith(ServiceConstants.BEARER_PREFIX)) {
      return false;
    }
    try {
      Claims claims = JwtUtils.parse(
          jwtProperties, auth.substring(ServiceConstants.BEARER_PREFIX.length()));
      return ServiceConstants.ROLE_ADMIN.equals(claims.get("role", String.class));
    } catch (Exception ex) {
      return false;
    }
  }

  private Mono<Map<String, String>> probe(String serviceId) {
    List<ServiceInstance> instances = discoveryClient.getInstances(serviceId);
    if (instances == null || instances.isEmpty()) {
      return Mono.just(Map.of("service", serviceId, "status", "DOWN"));
    }
    ServiceInstance inst = instances.get(0);
    String url = "http://" + inst.getHost() + ":" + inst.getPort() + "/actuator/health";
    return webClient.get()
        .uri(url)
        .retrieve()
        .bodyToMono(String.class)
        .map(body -> Map.of("service", serviceId, "status", body.contains("\"UP\"") ? "UP" : "DOWN"))
        .onErrorResume(ex -> Mono.just(Map.of("service", serviceId, "status", "DOWN")));
  }
}

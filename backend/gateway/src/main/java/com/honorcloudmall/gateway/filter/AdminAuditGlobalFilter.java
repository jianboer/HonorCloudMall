package com.honorcloudmall.gateway.filter;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.security.InternalTokenProperties;
import com.honorcloudmall.common.security.JwtProperties;
import com.honorcloudmall.common.security.JwtUtils;
import io.jsonwebtoken.Claims;
import java.util.HashMap;
import java.util.Map;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AdminAuditGlobalFilter implements GlobalFilter, Ordered {
  private final WebClient webClient;
  private final JwtProperties jwtProperties;
  private final InternalTokenProperties internalTokenProperties;

  public AdminAuditGlobalFilter(
      WebClient.Builder builder,
      JwtProperties jwtProperties,
      InternalTokenProperties internalTokenProperties) {
    this.webClient = builder.build();
    this.jwtProperties = jwtProperties;
    this.internalTokenProperties = internalTokenProperties;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    HttpMethod method = exchange.getRequest().getMethod();
    String path = exchange.getRequest().getURI().getPath();
  if (method == null || (!HttpMethod.POST.equals(method) && !HttpMethod.PUT.equals(method) && !HttpMethod.DELETE.equals(method))) {
      return chain.filter(exchange);
    }
    if (!path.contains("/admin/")) {
      return chain.filter(exchange);
    }
    Long operatorId = null;
    String username = null;
    String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (auth != null && auth.startsWith(ServiceConstants.BEARER_PREFIX)) {
      try {
        Claims claims = JwtUtils.parse(jwtProperties, auth.substring(ServiceConstants.BEARER_PREFIX.length()));
        operatorId = claims.get("uid", Long.class);
        username = claims.getSubject();
      } catch (Exception ignored) {
        return chain.filter(exchange);
      }
    }
    final Long opId = operatorId;
    final String opName = username;
    return chain.filter(exchange).then(Mono.defer(() -> {
      HttpStatusCode status = exchange.getResponse().getStatusCode();
      if (status == null || !status.is2xxSuccessful()) {
        return Mono.empty();
      }
      Map<String, Object> body = new HashMap<>();
      if (opId != null) {
        body.put("operatorId", opId);
      }
      body.put("operatorName", opName != null ? opName : "admin");
      body.put("action", "ADMIN_" + method.name());
      body.put("method", method.name());
      body.put("path", path);
      return webClient.post()
          .uri("http://identity-service/api/users/internal/admin-audit")
          .header(ServiceConstants.HEADER_INTERNAL_TOKEN, internalTokenProperties.getToken())
          .bodyValue(body)
          .retrieve()
          .bodyToMono(Void.class)
          .onErrorResume(ex -> Mono.empty());
    }));
  }

  @Override
  public int getOrder() {
    return Ordered.LOWEST_PRECEDENCE;
  }
}
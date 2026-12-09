package com.honorcloudmall.gateway.filter;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.security.JwtProperties;
import com.honorcloudmall.common.security.JwtUtils;
import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {
  private final JwtProperties jwtProperties;

  public JwtAuthGlobalFilter(JwtProperties jwtProperties) {
    this.jwtProperties = jwtProperties;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String path = exchange.getRequest().getURI().getPath();
    if (isPublic(path, exchange.getRequest().getMethod().name())) {
      return chain.filter(exchange);
    }
    String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (auth == null || !auth.startsWith(ServiceConstants.BEARER_PREFIX)) {
      exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      return exchange.getResponse().setComplete();
    }
    try {
      String token = auth.substring(ServiceConstants.BEARER_PREFIX.length());
      Claims claims = JwtUtils.parse(jwtProperties, token);
      Long userId = claims.get("uid", Long.class);
      String role = claims.get("role", String.class);
      if (path.startsWith("/api/admin/") && !ServiceConstants.ROLE_ADMIN.equals(role)) {
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        return exchange.getResponse().setComplete();
      }
      if (path.contains("/admin/") && !path.startsWith("/api/admin/")
          && !ServiceConstants.ROLE_ADMIN.equals(role)) {
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        return exchange.getResponse().setComplete();
      }
      ServerHttpRequest mutated = exchange.getRequest().mutate()
          .header(ServiceConstants.HEADER_USER_ID, String.valueOf(userId))
          .header(ServiceConstants.HEADER_USER_ROLE, role)
          .header("X-Username", claims.getSubject())
          .build();
      return chain.filter(exchange.mutate().request(mutated).build());
    } catch (Exception ex) {
      exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      return exchange.getResponse().setComplete();
    }
  }

  private boolean isPublic(String path, String method) {
    if (path.startsWith("/api/auth/")) {
      return true;
    }
    if (path.startsWith("/api/products") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.startsWith("/api/promotions/coupons") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.startsWith("/api/home/") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.startsWith("/api/products/banners") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.startsWith("/api/products/shops") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.startsWith("/api/products/brands") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.equals("/api/products/categories/tree") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.matches("/api/products/\\d+/reviews") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.startsWith("/api/promotions/seckill/ongoing") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.startsWith("/api/promotions/full-reduction/rules") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.startsWith("/api/users/points/tier-plans") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.matches("/api/inventory/\\d+") && "GET".equalsIgnoreCase(method)) {
      return true;
    }
    if (path.startsWith("/api/trade/payments/mock/")) {
      return true;
    }
    if (path.contains("/internal/")) {
      return true;
    }
    return false;
  }

  @Override
  public int getOrder() {
    return -100;
  }
}
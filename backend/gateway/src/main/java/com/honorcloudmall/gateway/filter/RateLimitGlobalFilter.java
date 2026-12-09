package com.honorcloudmall.gateway.filter;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.redis.RateLimitService;
import com.honorcloudmall.common.security.JwtProperties;
import com.honorcloudmall.common.security.JwtUtils;
import io.jsonwebtoken.Claims;
import java.time.Duration;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class RateLimitGlobalFilter implements GlobalFilter, Ordered {
  private final RateLimitService rateLimitService;
  private final JwtProperties jwtProperties;

  public RateLimitGlobalFilter(RateLimitService rateLimitService, JwtProperties jwtProperties) {
    this.rateLimitService = rateLimitService;
    this.jwtProperties = jwtProperties;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String path = exchange.getRequest().getURI().getPath();
    String ip = clientIp(exchange);
    HttpMethod method = exchange.getRequest().getMethod();

    if (path.startsWith("/api/")) {
      if (!rateLimitService.allow("gw:api:" + ip, 400, Duration.ofMinutes(1))) {
        return tooMany(exchange);
      }
      String userId = userIdFromJwt(exchange);
      if (userId != null
          && !rateLimitService.allow("gw:user:" + userId, 800, Duration.ofMinutes(1))) {
        return tooMany(exchange);
      }
    }

    if ("/api/auth/login".equals(path) && HttpMethod.POST.equals(method)) {
      if (!rateLimitService.allow("gw:login:" + ip, 30, Duration.ofMinutes(1))) {
        return tooMany(exchange);
      }
    }

    if (path.contains("/seckill/") && path.endsWith("/claim")) {
      if (!rateLimitService.allow("gw:seckill:" + ip, 30, Duration.ofMinutes(1))) {
        return tooMany(exchange);
      }
    }

    if (HttpMethod.POST.equals(method) && (path.equals("/api/trade/orders")
        || path.matches("/api/trade/orders/\\d+/pay")
        || path.equals("/api/trade/orders/direct"))) {
      if (!rateLimitService.allow("gw:trade:mutate:" + ip, 120, Duration.ofMinutes(1))) {
        return tooMany(exchange);
      }
    }

    return chain.filter(exchange);
  }

  private String userIdFromJwt(ServerWebExchange exchange) {
    String auth = exchange.getRequest().getHeaders().getFirst(ServiceConstants.HEADER_AUTHORIZATION);
    if (auth == null || !auth.startsWith(ServiceConstants.BEARER_PREFIX)) {
      return null;
    }
    try {
      Claims claims = JwtUtils.parse(jwtProperties, auth.substring(ServiceConstants.BEARER_PREFIX.length()));
      Object sub = claims.getSubject();
      return sub != null ? sub.toString() : null;
    } catch (Exception ignored) {
      return null;
    }
  }

  private static String clientIp(ServerWebExchange exchange) {
    String forwarded = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
    if (forwarded != null && !forwarded.isBlank()) {
      int comma = forwarded.indexOf(',');
      return (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
    }
    return exchange.getRequest().getRemoteAddress() != null
        ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
        : "unknown";
  }

  private static Mono<Void> tooMany(ServerWebExchange exchange) {
    exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
    return exchange.getResponse().setComplete();
  }

  @Override
  public int getOrder() {
    return -110;
  }
}
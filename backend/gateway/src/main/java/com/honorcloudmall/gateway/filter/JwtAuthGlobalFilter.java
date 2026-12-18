package com.honorcloudmall.gateway.filter;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.security.JwtProperties;
import com.honorcloudmall.common.security.JwtUtils;
import io.jsonwebtoken.Claims;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {
  private final JwtProperties jwtProperties;
  private final String internalToken;
  private final List<String> extraPublicPaths;

  public JwtAuthGlobalFilter(JwtProperties jwtProperties,
      @Value("${honor.internal.token:}") String internalToken,
      @Value("${honor.gateway.public-paths:}") List<String> extraPublicPaths) {
    this.jwtProperties = jwtProperties;
    this.internalToken = internalToken;
    this.extraPublicPaths = extraPublicPaths == null
        ? List.of()
        : extraPublicPaths.stream().filter(p -> p != null && !p.isBlank()).toList();
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String path = normalizePortalPath(exchange.getRequest().getURI().getPath());
    String method = exchange.getRequest().getMethod() == null
        ? "GET"
        : exchange.getRequest().getMethod().name();

    // CORS 预检不带 Authorization，必须放行
    if (HttpMethod.OPTIONS.matches(method)) {
      return chain.filter(stripIdentityHeaders(exchange));
    }

    // internal 接口独立鉴权，不经过用户 JWT，且剥离任何伪造的用户身份头
    if (path.contains("/internal/")) {
      return handleInternal(exchange, chain);
    }

    boolean publicPath = isPublic(path, method);
    String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    String bearer = extractBearer(auth);

    if (bearer == null) {
      if (publicPath) {
        return chain.filter(stripIdentityHeaders(exchange));
      }
      return unauthorized(exchange, "未登录或登录已过期，请重新登录");
    }

    try {
      Claims claims = JwtUtils.parse(jwtProperties, bearer);
      Long userId = toLong(claims.get("uid"));
      String role = claims.get("role", String.class);
      String username = claims.getSubject();

      if (path.startsWith("/api/admin/") && !ServiceConstants.ROLE_ADMIN.equals(role)) {
        return forbidden(exchange, "需要管理员权限");
      }
      if (path.contains("/admin/") && !path.startsWith("/api/admin/")
          && !ServiceConstants.ROLE_ADMIN.equals(role)) {
        return forbidden(exchange, "需要管理员权限");
      }
      if (userId == null && requiresUserId(path, method)) {
        return unauthorized(exchange, "登录凭证无效（缺少用户身份），请重新登录");
      }

      ServerHttpRequest mutated = exchange.getRequest().mutate()
          .headers(h -> {
            h.remove(ServiceConstants.HEADER_USER_ID);
            h.remove(ServiceConstants.HEADER_USER_ROLE);
            h.remove("X-Username");
            if (userId != null) {
              h.set(ServiceConstants.HEADER_USER_ID, String.valueOf(userId));
            }
            if (role != null && !role.isBlank()) {
              h.set(ServiceConstants.HEADER_USER_ROLE, role);
            }
            if (username != null && !username.isBlank()) {
              h.set("X-Username", username);
            }
          })
          .build();
      return chain.filter(exchange.mutate().request(mutated).build());
    } catch (Exception ex) {
      if (publicPath) {
        return chain.filter(stripIdentityHeaders(exchange));
      }
      return unauthorized(exchange, "登录已过期或令牌无效，请重新登录");
    }
  }

  private static ServerWebExchange stripIdentityHeaders(ServerWebExchange exchange) {
    ServerHttpRequest cleaned = exchange.getRequest().mutate()
        .headers(h -> {
          h.remove(ServiceConstants.HEADER_USER_ID);
          h.remove(ServiceConstants.HEADER_USER_ROLE);
          h.remove("X-Username");
        })
        .build();
    return exchange.mutate().request(cleaned).build();
  }

  private static String extractBearer(String auth) {
    if (auth == null || auth.isBlank()) {
      return null;
    }
    String trimmed = auth.trim();
    if (trimmed.length() > 7 && trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
      String token = trimmed.substring(7).trim();
      return token.isEmpty() ? null : token;
    }
    return null;
  }

  /** Agent 画像/权限/Skill/执行等必须带登录用户 */
  private static boolean requiresUserId(String path, String method) {
    if (isAgentPublic(path)) {
      return false;
    }
    if (path.startsWith("/api/search/agent/")) {
      return true;
    }
    return !"GET".equalsIgnoreCase(method) && !path.startsWith("/api/auth/");
  }

  private static boolean isAgentPublic(String path) {
    return path.equals("/api/search/agent/chat")
        || path.equals("/api/search/agent/tools")
        || path.startsWith("/api/search/agent/templates")
        || path.equals("/api/search/agent/merchant/templates")
        || path.equals("/api/search/agent/platform/templates");
  }

  private static Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
    return writeJson(exchange, HttpStatus.UNAUTHORIZED, 401, message);
  }

  private static Mono<Void> forbidden(ServerWebExchange exchange, String message) {
    return writeJson(exchange, HttpStatus.FORBIDDEN, 403, message);
  }

  private static Mono<Void> writeJson(ServerWebExchange exchange, HttpStatus status, int code, String message) {
    byte[] bytes = ("{\"code\":" + code + ",\"message\":\"" + escapeJson(message) + "\",\"data\":null}")
        .getBytes(StandardCharsets.UTF_8);
    exchange.getResponse().setStatusCode(status);
    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
    exchange.getResponse().getHeaders().setContentLength(bytes.length);
    DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
    return exchange.getResponse().writeWith(Mono.just(buffer));
  }

  private static String escapeJson(String s) {
    if (s == null) {
      return "";
    }
    return s.replace("\\", "\\\\").replace("\"", "\\\"");
  }

  /** 任意方法都可匿名访问的公开前缀，集中维护避免散落 if 链漏配。 */
  private static final List<String> ANY_METHOD_PUBLIC_PREFIXES = List.of(
      "/api/auth/",
      "/api/trade/payments/mock/",
      "/api/search/assistant/",
      "/api/aftersale/diagnosis/");

  /** 仅 GET 匿名可访问的公开前缀。 */
  private static final List<String> GET_ONLY_PUBLIC_PREFIXES = List.of(
      "/api/home/",
      "/api/aftersale/return-reasons",
      "/api/promotions/seckill/ongoing",
      "/api/promotions/group-buy/ongoing",
      "/api/promotions/flash/ongoing",
      "/api/trade/settings/return-address",
      "/api/promotions/group-buy/teams/code/",
      "/api/products/scene-bundles",
      "/api/products/compare/summary",
      "/api/promotions/full-reduction/rules",
      "/api/users/points/tier-plans");

  private boolean isPublic(String path, String method) {
    if (ANY_METHOD_PUBLIC_PREFIXES.stream().anyMatch(path::startsWith)
        || isAgentPublic(path)
        || extraPublicPaths.stream().anyMatch(path::startsWith)) {
      return true;
    }
    if (!"GET".equalsIgnoreCase(method)) {
      return false;
    }
    if (GET_ONLY_PUBLIC_PREFIXES.stream().anyMatch(path::startsWith)) {
      return true;
    }
    if (path.startsWith("/api/products")) {
      return !requiresProductAuth(path);
    }
    if (path.startsWith("/api/promotions/coupons")) {
      return !path.startsWith("/api/promotions/coupons/mine");
    }
    if (path.startsWith("/api/search/") && !path.startsWith("/api/search/admin/")) {
      // Agent 除公开接口外必须鉴权
      return !requiresUserId(path, method);
    }
    if (path.startsWith("/api/brands")) {
      return !requiresBrandAuth(path);
    }
    return path.matches("/api/inventory/\\d+");
  }

  /** internal 接口要求携带共享内部令牌，校验通过后剥离一切用户身份头再转发。 */
  private Mono<Void> handleInternal(ServerWebExchange exchange, GatewayFilterChain chain) {
    if (internalToken == null || internalToken.isBlank()) {
      return forbidden(exchange, "网关未配置内部令牌，无法转发 internal 请求");
    }
    String token = exchange.getRequest().getHeaders().getFirst(ServiceConstants.HEADER_INTERNAL_TOKEN);
    if (!internalToken.equals(token)) {
      return forbidden(exchange, "internal 接口仅限服务间调用");
    }
    return chain.filter(stripIdentityHeaders(exchange));
  }

  private static boolean requiresProductAuth(String path) {
    return path.startsWith("/api/products/search/history")
        || path.startsWith("/api/products/footprints")
        || path.startsWith("/api/products/alerts")
        || path.startsWith("/api/products/devices")
        || path.contains("/admin/");
  }

  private static boolean requiresBrandAuth(String path) {
    return path.startsWith("/api/brands/followed") || path.contains("/follow");
  }

  private static String normalizePortalPath(String path) {
    if (path.startsWith("/api/portal/")) {
      return "/api/" + path.substring("/api/portal/".length());
    }
    return path;
  }

  private static Long toLong(Object value) {
    if (value instanceof Number number) {
      return number.longValue();
    }
    if (value instanceof String text && !text.isBlank()) {
      try {
        return Long.parseLong(text.trim());
      } catch (NumberFormatException ignored) {
        return null;
      }
    }
    return null;
  }

  @Override
  public int getOrder() {
    return -100;
  }
}

package com.honorcloudmall.gateway.filter;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.security.InternalTokenProperties;
import com.honorcloudmall.common.security.JwtProperties;
import com.honorcloudmall.common.security.JwtUtils;
import io.jsonwebtoken.Claims;
import java.nio.charset.StandardCharsets;
import java.util.List;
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
  /** 精确匹配的公开路径（任意方法） */
  private static final List<String> PUBLIC_EXACT = List.of(
      "/api/aftersale/return-reasons",
      "/api/trade/settings/return-address");

  /** 前缀匹配的公开路径（任意方法） */
  private static final List<String> PUBLIC_PREFIX_ANY = List.of(
      "/api/auth/",
      "/api/trade/payments/mock/",
      "/api/search/assistant/",
      "/api/aftersale/diagnosis/");

  /** 仅 GET 公开的前缀 */
  private static final List<String> PUBLIC_PREFIX_GET = List.of(
      "/api/home/",
      "/api/products/scene-bundles",
      "/api/products/compare/summary",
      "/api/promotions/seckill/ongoing",
      "/api/promotions/group-buy/ongoing",
      "/api/promotions/flash/ongoing",
      "/api/promotions/group-buy/teams/code/",
      "/api/promotions/full-reduction/rules",
      "/api/users/points/tier-plans");

  private final JwtProperties jwtProperties;
  private final InternalTokenProperties internalTokenProperties;

  public JwtAuthGlobalFilter(JwtProperties jwtProperties, InternalTokenProperties internalTokenProperties) {
    this.jwtProperties = jwtProperties;
    this.internalTokenProperties = internalTokenProperties;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String path = normalizePortalPath(exchange.getRequest().getURI().getPath());
    String method = exchange.getRequest().getMethod() == null
        ? "GET"
        : exchange.getRequest().getMethod().name();

    // 外部不可经网关访问 internal；服务间走直连 + X-Internal-Token
    if (path.contains("/internal/")) {
      return forbidden(exchange, "内部接口不可经网关访问");
    }

    // CORS 预检不带 Authorization，必须放行
    if (HttpMethod.OPTIONS.matches(method)) {
      return chain.filter(stripIdentityHeaders(exchange));
    }

    boolean publicPath = isPublic(path, method);
    String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    String bearer = extractBearer(auth);

    if (bearer == null) {
      if (publicPath) {
        return chain.filter(withInternalToken(stripIdentityHeaders(exchange)));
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
            h.remove(ServiceConstants.HEADER_USERNAME);
            h.remove(ServiceConstants.HEADER_INTERNAL_TOKEN);
            h.set(ServiceConstants.HEADER_INTERNAL_TOKEN, internalTokenProperties.getToken());
            if (userId != null) {
              h.set(ServiceConstants.HEADER_USER_ID, String.valueOf(userId));
            }
            if (role != null && !role.isBlank()) {
              h.set(ServiceConstants.HEADER_USER_ROLE, role);
            }
            if (username != null && !username.isBlank()) {
              h.set(ServiceConstants.HEADER_USERNAME, username);
            }
          })
          .build();
      return chain.filter(exchange.mutate().request(mutated).build());
    } catch (Exception ex) {
      if (publicPath) {
        return chain.filter(withInternalToken(stripIdentityHeaders(exchange)));
      }
      return unauthorized(exchange, "登录已过期或令牌无效，请重新登录");
    }
  }

  private ServerWebExchange withInternalToken(ServerWebExchange exchange) {
    ServerHttpRequest mutated = exchange.getRequest().mutate()
        .headers(h -> {
          h.remove(ServiceConstants.HEADER_INTERNAL_TOKEN);
          h.set(ServiceConstants.HEADER_INTERNAL_TOKEN, internalTokenProperties.getToken());
        })
        .build();
    return exchange.mutate().request(mutated).build();
  }

  private static ServerWebExchange stripIdentityHeaders(ServerWebExchange exchange) {
    ServerHttpRequest cleaned = exchange.getRequest().mutate()
        .headers(h -> {
          h.remove(ServiceConstants.HEADER_USER_ID);
          h.remove(ServiceConstants.HEADER_USER_ROLE);
          h.remove(ServiceConstants.HEADER_USERNAME);
          h.remove(ServiceConstants.HEADER_INTERNAL_TOKEN);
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

  private boolean isPublic(String path, String method) {
    for (String exact : PUBLIC_EXACT) {
      if (path.equals(exact)) {
        return true;
      }
    }
    for (String prefix : PUBLIC_PREFIX_ANY) {
      if (path.startsWith(prefix)) {
        return true;
      }
    }
    if (isAgentPublic(path)) {
      return true;
    }
    if (!"GET".equalsIgnoreCase(method)) {
      return false;
    }
    for (String prefix : PUBLIC_PREFIX_GET) {
      if (path.startsWith(prefix)) {
        return true;
      }
    }
    if (path.startsWith("/api/products")) {
      return !requiresProductAuth(path);
    }
    if (path.startsWith("/api/promotions/coupons")) {
      return !path.startsWith("/api/promotions/coupons/mine");
    }
    if (path.startsWith("/api/search/") && !path.startsWith("/api/search/admin/")) {
      return !requiresUserId(path, method);
    }
    if (path.startsWith("/api/brands")) {
      return !requiresBrandAuth(path);
    }
    return path.matches("/api/inventory/\\d+");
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

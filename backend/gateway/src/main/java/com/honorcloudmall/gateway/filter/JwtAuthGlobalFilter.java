package com.honorcloudmall.gateway.filter;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.security.JwtProperties;
import com.honorcloudmall.common.security.JwtUtils;
import io.jsonwebtoken.Claims;
import java.nio.charset.StandardCharsets;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
    String path = normalizePortalPath(exchange.getRequest().getURI().getPath());
    String method = exchange.getRequest().getMethod() == null
        ? "GET"
        : exchange.getRequest().getMethod().name();
    boolean publicPath = isPublic(path, method);
    String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (auth == null || !auth.startsWith(ServiceConstants.BEARER_PREFIX)) {
      if (publicPath) {
        return chain.filter(exchange);
      }
      return unauthorized(exchange, "未登录或登录已过期，请重新登录后再使用 Agent 执行");
    }
    try {
      String token = auth.substring(ServiceConstants.BEARER_PREFIX.length());
      Claims claims = JwtUtils.parse(jwtProperties, token);
      Long userId = toLong(claims.get("uid"));
      String role = claims.get("role", String.class);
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
      ServerHttpRequest.Builder builder = exchange.getRequest().mutate();
      // 避免下游重复头；强制以网关解析结果为准
      builder.headers(h -> {
        h.remove(ServiceConstants.HEADER_USER_ID);
        h.remove(ServiceConstants.HEADER_USER_ROLE);
        h.remove("X-Username");
      });
      if (userId != null) {
        builder.header(ServiceConstants.HEADER_USER_ID, String.valueOf(userId));
      }
      if (role != null) {
        builder.header(ServiceConstants.HEADER_USER_ROLE, role);
      }
      if (claims.getSubject() != null) {
        builder.header("X-Username", claims.getSubject());
      }
      return chain.filter(exchange.mutate().request(builder.build()).build());
    } catch (Exception ex) {
      if (publicPath) {
        return chain.filter(exchange);
      }
      return unauthorized(exchange, "登录已过期或令牌无效，请重新登录");
    }
  }

  private static boolean requiresUserId(String path, String method) {
    if (path.startsWith("/api/search/agent/run")
        || path.startsWith("/api/search/agent/permissions")
        || path.startsWith("/api/search/agent/profile")
        || path.startsWith("/api/search/agent/skills")
        || path.startsWith("/api/search/agent/merchant")
        || path.startsWith("/api/search/agent/platform")) {
      return true;
    }
    return !"GET".equalsIgnoreCase(method) && !path.startsWith("/api/auth/");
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
    if (path.startsWith("/api/auth/")) {
      return true;
    }
    if (path.contains("/internal/")) {
      return true;
    }
    if (path.startsWith("/api/trade/payments/mock/")) {
      return true;
    }
    if (path.startsWith("/api/search/assistant/")) {
      return true;
    }
    if (path.equals("/api/search/agent/chat") || path.startsWith("/api/search/agent/templates")) {
      return true;
    }
    if (path.equals("/api/search/agent/tools")) {
      return true;
    }
    if (path.startsWith("/api/aftersale/diagnosis/")) {
      return true;
    }
    if (!"GET".equalsIgnoreCase(method)) {
      return false;
    }
    if (path.startsWith("/api/products")) {
      return !requiresProductAuth(path);
    }
    if (path.startsWith("/api/promotions/coupons")) {
      return !path.startsWith("/api/promotions/coupons/mine");
    }
    if (path.startsWith("/api/home/")) {
      return true;
    }
    if (path.startsWith("/api/search/") && !path.startsWith("/api/search/admin/")) {
      // Agent 执行/权限/画像/Skill 必须鉴权，不可被「search GET 公开」规则放行
      return !requiresUserId(path, method);
    }
    if (path.startsWith("/api/brands")) {
      return !requiresBrandAuth(path);
    }
    if (path.equals("/api/aftersale/return-reasons")) {
      return true;
    }
    if (path.startsWith("/api/promotions/seckill/ongoing")) {
      return true;
    }
    if (path.startsWith("/api/promotions/group-buy/ongoing")) {
      return true;
    }
    if (path.startsWith("/api/promotions/flash/ongoing")) {
      return true;
    }
    if (path.equals("/api/trade/settings/return-address")) {
      return true;
    }
    if (path.startsWith("/api/promotions/group-buy/teams/code/")) {
      return true;
    }
    if (path.startsWith("/api/products/scene-bundles")) {
      return true;
    }
    if (path.startsWith("/api/products/compare/summary")) {
      return true;
    }
    if (path.startsWith("/api/promotions/full-reduction/rules")) {
      return true;
    }
    if (path.startsWith("/api/users/points/tier-plans")) {
      return true;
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

  /** mall-portal 路径与直连 /api 共用同一套鉴权规则 */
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
        return Long.parseLong(text);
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

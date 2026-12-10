package com.honorcloudmall.search.config;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.security.JwtProperties;
import com.honorcloudmall.common.security.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 网关未注入 X-User-Id 时，从 Authorization Bearer 自行解析，避免 Agent 接口 MissingRequestHeader。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 30)
public class JwtUserHeaderFilter extends OncePerRequestFilter {
  private final JwtProperties jwtProperties;

  public JwtUserHeaderFilter(JwtProperties jwtProperties) {
    this.jwtProperties = jwtProperties;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String existing = request.getHeader(ServiceConstants.HEADER_USER_ID);
    if (existing != null && !existing.isBlank()) {
      filterChain.doFilter(request, response);
      return;
    }
    String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (auth == null || auth.isBlank()) {
      filterChain.doFilter(request, response);
      return;
    }
    String trimmed = auth.trim();
    if (trimmed.length() <= 7 || !trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
      filterChain.doFilter(request, response);
      return;
    }
    try {
      Claims claims = JwtUtils.parse(jwtProperties, trimmed.substring(7).trim());
      Object uidObj = claims.get("uid");
      Long userId = null;
      if (uidObj instanceof Number n) {
        userId = n.longValue();
      } else if (uidObj instanceof String s && !s.isBlank()) {
        userId = Long.parseLong(s.trim());
      }
      if (userId == null) {
        filterChain.doFilter(request, response);
        return;
      }
      String role = claims.get("role", String.class);
      String username = claims.getSubject();
      filterChain.doFilter(new UserHeaderRequest(request, String.valueOf(userId), role, username), response);
    } catch (Exception ignored) {
      filterChain.doFilter(request, response);
    }
  }

  private static final class UserHeaderRequest extends HttpServletRequestWrapper {
    private final String userId;
    private final String role;
    private final String username;

    private UserHeaderRequest(HttpServletRequest request, String userId, String role, String username) {
      super(request);
      this.userId = userId;
      this.role = role;
      this.username = username;
    }

    @Override
    public String getHeader(String name) {
      if (ServiceConstants.HEADER_USER_ID.equalsIgnoreCase(name)) {
        return userId;
      }
      if (role != null && ServiceConstants.HEADER_USER_ROLE.equalsIgnoreCase(name)) {
        return role;
      }
      if (username != null && "X-Username".equalsIgnoreCase(name)) {
        return username;
      }
      return super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
      String value = getHeader(name);
      if (value != null
          && (ServiceConstants.HEADER_USER_ID.equalsIgnoreCase(name)
              || ServiceConstants.HEADER_USER_ROLE.equalsIgnoreCase(name)
              || "X-Username".equalsIgnoreCase(name))) {
        return Collections.enumeration(Collections.singletonList(value));
      }
      return super.getHeaders(name);
    }

    @Override
    public Enumeration<String> getHeaderNames() {
      Set<String> names = new LinkedHashSet<>();
      Enumeration<String> original = super.getHeaderNames();
      while (original.hasMoreElements()) {
        names.add(original.nextElement());
      }
      names.add(ServiceConstants.HEADER_USER_ID);
      if (role != null) {
        names.add(ServiceConstants.HEADER_USER_ROLE);
      }
      if (username != null) {
        names.add("X-Username");
      }
      return Collections.enumeration(names);
    }
  }
}

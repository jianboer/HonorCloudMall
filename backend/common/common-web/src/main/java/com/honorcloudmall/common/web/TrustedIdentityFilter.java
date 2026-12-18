package com.honorcloudmall.common.web;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.security.InternalTokenProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 信任边界：仅当携带合法 X-Internal-Token（网关或 Feign）时才信任身份头；
 * 否则剥离 X-User-*，避免直连服务端口伪造管理员。
 * /internal/ 路径必须带合法令牌。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class TrustedIdentityFilter extends OncePerRequestFilter {
  private static final Set<String> IDENTITY_HEADERS = Set.of(
      ServiceConstants.HEADER_USER_ID.toLowerCase(Locale.ROOT),
      ServiceConstants.HEADER_USER_ROLE.toLowerCase(Locale.ROOT),
      ServiceConstants.HEADER_USERNAME.toLowerCase(Locale.ROOT));

  private final InternalTokenProperties internalTokenProperties;

  public TrustedIdentityFilter(InternalTokenProperties internalTokenProperties) {
    this.internalTokenProperties = internalTokenProperties;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String path = request.getRequestURI() == null ? "" : request.getRequestURI();
    String provided = request.getHeader(ServiceConstants.HEADER_INTERNAL_TOKEN);
    boolean trusted = internalTokenProperties.matches(provided);

    if (path.contains("/internal/") && !trusted) {
      writeForbidden(response, "内部接口需要合法服务令牌");
      return;
    }

    HttpServletRequest downstream = trusted ? request : stripIdentityHeaders(request);
    filterChain.doFilter(downstream, response);
  }

  private static HttpServletRequest stripIdentityHeaders(HttpServletRequest request) {
    return new HttpServletRequestWrapper(request) {
      @Override
      public String getHeader(String name) {
        if (name != null && IDENTITY_HEADERS.contains(name.toLowerCase(Locale.ROOT))) {
          return null;
        }
        return super.getHeader(name);
      }

      @Override
      public Enumeration<String> getHeaders(String name) {
        if (name != null && IDENTITY_HEADERS.contains(name.toLowerCase(Locale.ROOT))) {
          return Collections.emptyEnumeration();
        }
        return super.getHeaders(name);
      }

      @Override
      public Enumeration<String> getHeaderNames() {
        List<String> names = Collections.list(super.getHeaderNames()).stream()
            .filter(n -> n == null || !IDENTITY_HEADERS.contains(n.toLowerCase(Locale.ROOT)))
            .toList();
        return Collections.enumeration(names);
      }
    };
  }

  private static void writeForbidden(HttpServletResponse response, String message) throws IOException {
    byte[] body = ("{\"code\":403,\"message\":\"" + escapeJson(message) + "\",\"data\":null}")
        .getBytes(StandardCharsets.UTF_8);
    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setContentLength(body.length);
    response.getOutputStream().write(body);
  }

  private static String escapeJson(String s) {
    if (s == null) {
      return "";
    }
    return s.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}

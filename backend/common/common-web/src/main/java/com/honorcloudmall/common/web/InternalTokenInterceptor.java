package com.honorcloudmall.common.web;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** 校验 /internal/ 接口只允许持有内部令牌的服务间调用，与用户身份头（X-User-Role 等）完全隔离。 */
@Component
public class InternalTokenInterceptor implements HandlerInterceptor {
  private final InternalTokenProperties properties;

  public InternalTokenInterceptor(InternalTokenProperties properties) {
    this.properties = properties;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    if (!request.getRequestURI().contains("/internal/")) {
      return true;
    }
    String expected = properties.getToken();
    if (expected == null || expected.isBlank()) {
      throw new BusinessException(ErrorCodes.FORBIDDEN, "服务未配置内部令牌，无法处理 internal 请求");
    }
    String token = request.getHeader(ServiceConstants.HEADER_INTERNAL_TOKEN);
    if (!expected.equals(token)) {
      throw new BusinessException(ErrorCodes.FORBIDDEN, "internal 接口仅限服务间调用");
    }
    return true;
  }
}

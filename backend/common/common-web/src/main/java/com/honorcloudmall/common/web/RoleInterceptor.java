package com.honorcloudmall.common.web;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RoleInterceptor implements HandlerInterceptor {
  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    if (!(handler instanceof HandlerMethod method)) {
      return true;
    }
    RequireRole onMethod = method.getMethodAnnotation(RequireRole.class);
    RequireRole onType = method.getBeanType().getAnnotation(RequireRole.class);
    RequireRole required = onMethod != null ? onMethod : onType;
    if (required == null) {
      return true;
    }
    String role = request.getHeader(ServiceConstants.HEADER_USER_ROLE);
    if (role == null || Arrays.stream(required.value()).noneMatch(r -> r.equals(role))) {
      throw new BusinessException(ErrorCodes.FORBIDDEN, "无权访问该资源");
    }
    return true;
  }
}
package com.honorcloudmall.common.web;

import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import feign.FeignException;
import feign.RetryableException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(BusinessException.class)
  @ResponseStatus(HttpStatus.OK)
  public ApiResponse<Void> handleBusiness(BusinessException ex) {
    return ApiResponse.fail(ex.getCode(), ex.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleValidation(MethodArgumentNotValidException ex) {
    FieldError fieldError = ex.getBindingResult().getFieldError();
    String msg = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
    return ApiResponse.fail(ErrorCodes.BAD_REQUEST, msg);
  }

  @ExceptionHandler(BindException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleBind(BindException ex) {
    FieldError fieldError = ex.getBindingResult().getFieldError();
    String msg = fieldError != null ? fieldError.getDefaultMessage() : "参数绑定失败";
    return ApiResponse.fail(ErrorCodes.BAD_REQUEST, msg);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleConstraint(ConstraintViolationException ex) {
    String msg = ex.getConstraintViolations().stream()
        .map(ConstraintViolation::getMessage)
        .findFirst()
        .orElse("参数校验失败");
    return ApiResponse.fail(ErrorCodes.BAD_REQUEST, msg);
  }

  /** 损坏 JSON / 无法反序列化请求体 → 明确 400，避免落成「系统繁忙」500 */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleUnreadable(HttpMessageNotReadableException ex) {
    log.warn("Unreadable request body: {}", rootMessage(ex));
    return ApiResponse.fail(ErrorCodes.BAD_REQUEST, "请求体不是合法 JSON 或字段类型错误");
  }

  /** 路径/查询参数类型不匹配，如 /products/not-a-number → 400 */
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
    String name = ex.getName() != null ? ex.getName() : "参数";
    Class<?> required = ex.getRequiredType();
    String expect = required != null ? required.getSimpleName() : "正确类型";
    return ApiResponse.fail(ErrorCodes.BAD_REQUEST, "参数「" + name + "」格式错误，需要 " + expect);
  }

  @ExceptionHandler(MissingRequestHeaderException.class)
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  public ApiResponse<Void> handleMissingHeader(MissingRequestHeaderException ex) {
    String name = ex.getHeaderName();
    if (ServiceConstants.HEADER_USER_ID.equalsIgnoreCase(name)
        || "X-User-Id".equalsIgnoreCase(name)) {
      return ApiResponse.fail(ErrorCodes.UNAUTHORIZED, "请先登录后再操作");
    }
    return ApiResponse.fail(ErrorCodes.BAD_REQUEST, "缺少请求头 " + name);
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleMissingParam(MissingServletRequestParameterException ex) {
    return ApiResponse.fail(ErrorCodes.BAD_REQUEST, "缺少参数 " + ex.getParameterName());
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
    return ApiResponse.fail(ErrorCodes.BAD_REQUEST, "不支持的请求方法 " + ex.getMethod());
  }

  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleMediaType(HttpMediaTypeNotSupportedException ex) {
    return ApiResponse.fail(ErrorCodes.BAD_REQUEST, "不支持的 Content-Type");
  }

  @ExceptionHandler(IllegalArgumentException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiResponse<Void> handleIllegalArgument(IllegalArgumentException ex) {
    String msg = ex.getMessage();
    return ApiResponse.fail(ErrorCodes.BAD_REQUEST, msg != null && !msg.isBlank() ? msg : "参数不合法");
  }

  @ExceptionHandler(NoResourceFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ApiResponse<Void> handleNoResource(NoResourceFoundException ex) {
    return ApiResponse.fail(ErrorCodes.NOT_FOUND, "接口不存在");
  }

  @ExceptionHandler(RetryableException.class)
  @ResponseStatus(HttpStatus.OK)
  public ApiResponse<Void> handleFeignRetry(RetryableException ex) {
    log.warn("Feign retryable failure: {}", ex.getMessage());
    return ApiResponse.fail(ErrorCodes.INTERNAL, "依赖服务响应超时，请稍后重试");
  }

  @ExceptionHandler(FeignException.class)
  @ResponseStatus(HttpStatus.OK)
  public ApiResponse<Void> handleFeign(FeignException ex) {
    log.warn("Feign failure status={}: {}", ex.status(), ex.getMessage());
    if (ex.status() == 404) {
      return ApiResponse.fail(ErrorCodes.NOT_FOUND, "依赖服务资源不存在");
    }
    if (ex.status() >= 500 || ex.status() < 0) {
      return ApiResponse.fail(ErrorCodes.INTERNAL, "依赖服务暂时不可用，请稍后重试");
    }
    return ApiResponse.fail(ErrorCodes.INTERNAL, "调用依赖服务失败");
  }

  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public ApiResponse<Void> handleOther(Exception ex) {
    log.error("Unhandled exception", ex);
    return ApiResponse.fail(ErrorCodes.INTERNAL, "系统繁忙，请稍后重试");
  }

  private static String rootMessage(Throwable ex) {
    Throwable cur = ex;
    while (cur.getCause() != null && cur.getCause() != cur) {
      cur = cur.getCause();
    }
    return cur.getMessage();
  }
}
